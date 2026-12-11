#!/usr/bin/env bash
# Runs the whole script of this part on your machine (needs Docker). Every command is printed with a $ and then comes the real output.
# On Git Bash for Windows: MSYS_NO_PATHCONV=1 so the paths in docker commands are not rewritten, pwd -W for the volume path.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"
HERE="$(pwd -W 2>/dev/null || pwd)"
CONTROLLER=src/main/java/com/moc/orderapi/InfoController.java

run() { echo "\$ $*"; eval "$@" 2>&1; echo "[exit code $?]"; echo; }
# Runs a command (drops the output to stay short) and prints how many seconds it took
timed() {
  echo "\$ $*"
  local t0 t1; t0=$(date +%s.%N)
  eval "$@" > /dev/null 2>&1
  t1=$(date +%s.%N)
  awk -v a="$t0" -v b="$t1" 'BEGIN{printf "-> took %.1f seconds\n\n", b-a}'
}
section() { echo; echo "################ $*"; }

for t in 1 2 two-stage cache-libraries layered; do docker rmi -f order-api:$t >/dev/null 2>&1; done
docker rm -f order-api >/dev/null 2>&1
docker volume rm -f moc-m2-demo >/dev/null 2>&1
rm -rf target
cp "$CONTROLLER" /tmp/InfoController.java.original

section "1. Base images: JDK and JRE"
docker pull -q eclipse-temurin:25-jre >/dev/null 2>&1
run "docker images eclipse-temurin"

section "2. Build the jar to see the layers that Spring Boot can split (Maven in a container)"
timed "docker run --rm -v \"$HERE\":/app -v moc-m2-demo:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn -q package -DskipTests"
run "docker run --rm -v \"$HERE/target\":/t eclipse-temurin:25-jre java -Djarmode=tools -jar /t/order-api-0.0.1-SNAPSHOT.jar list-layers"

# For each Dockerfile: delete the cache, build for the first time, change one line of code, build again. Measure each one separately so the three do not share each other's cache.
time_one() {
  local file="$1" tag="$2"
  section "3. $file: build for the first time, then change one line of code and build again"
  docker builder prune -af >/dev/null 2>&1
  timed "docker build -f $file -t order-api:$tag ."
  sed -i 's/"customer", "Lan"/"customer", "Minh"/' "$CONTROLLER"
  timed "docker build -f $file -t order-api:$tag ."
  run "docker history --format 'table {{.Size}}	{{.CreatedBy}}' order-api:$tag | head -n 7"
  cp /tmp/InfoController.java.original "$CONTROLLER"
}
time_one Dockerfile.1-two-stage two-stage
time_one Dockerfile.2-cache-libraries cache-libraries
time_one Dockerfile.3-layered-jar layered

section "4. The size of the three images, and the layers of the layered image (your own layer is on top)"
run "docker images order-api --filter reference='order-api:*-*' --filter reference='order-api:layered'"
run "docker history --format 'table {{.Size}}\t{{.CreatedBy}}' order-api:layered | head -n 9"

section "5. Run the layered image"
run "docker run -d --name order-api -p 8081:8080 order-api:layered"
for i in $(seq 1 60); do curl -sf http://localhost:8081/health >/dev/null && break; sleep 1; done
run "curl -s http://localhost:8081/health"
run "docker exec order-api id -un"
run "docker logs order-api 2>&1 | tail -n 2"
run "docker stop order-api"
docker rm order-api >/dev/null
