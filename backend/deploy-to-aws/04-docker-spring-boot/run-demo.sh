#!/usr/bin/env bash
# Runs the whole script of this part on your machine (needs Docker). Every command is printed with a $ and then comes the real output.
# On Git Bash for Windows: set MSYS_NO_PATHCONV=1 so the paths in docker commands are not rewritten, and use pwd -W for the volume path.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"
HERE="$(pwd -W 2>/dev/null || pwd)"

run() { echo "\$ $*"; eval "$@" 2>&1; echo "[exit code $?]"; echo; }
# Runs a command (drops the output to stay short) and prints how many seconds it took
timed() {
  echo "\$ $*"
  local t0 t1; t0=$(date +%s.%N)
  eval "$@" > /dev/null 2>&1
  local rc=$?
  t1=$(date +%s.%N)
  awk -v a="$t0" -v b="$t1" 'BEGIN{printf "-> took %.1f seconds\n\n", b-a}'
}
section() { echo; echo "################ $*"; }

docker rm -f order-api >/dev/null 2>&1
docker rmi -f order-api:1 order-api:2 >/dev/null 2>&1
docker volume rm -f moc-m2-demo >/dev/null 2>&1
docker builder prune -af >/dev/null 2>&1   # delete the build cache so the "first time" measurement is real
cp src/main/java/com/moc/orderapi/InfoController.java /tmp/InfoController.java.original

section "1. Build the jar with Maven in a container (the volume moc-m2-demo keeps the downloaded libraries)"
BUILD_JAR="docker run --rm -v \"$HERE\":/app -v moc-m2-demo:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn -q package -DskipTests"
timed "$BUILD_JAR"
run "ls -l target/order-api-0.0.1-SNAPSHOT.jar"

section "2. Build the image from the Dockerfile (way 1: copy the jar in)"
timed "docker build -t order-api:1 ."
run "docker images order-api:1"
run "docker history order-api:1"

section "3. Run the container: map port 8081 of the machine to 8080 in the container, pass the shop name through an environment variable"
run "docker run -d --name order-api -p 8081:8080 -e MOC_SHOP_NAME='Moc Saigon' order-api:1"
until curl -sf http://localhost:8081/health >/dev/null; do sleep 1; done
run "curl -s http://localhost:8081/health"
run "curl -s http://localhost:8081/info"
run "curl -s http://localhost:8081/orders/7"
run "docker ps --filter name=order-api --format 'table {{.Names}}\t{{.Image}}\t{{.Ports}}\t{{.Status}}'"
run "docker logs order-api 2>&1 | tail -n 4"
run "docker exec order-api hostname"

section "4. Stop the container"
timed "docker stop order-api"
run "docker inspect -f 'exit code of the container: {{.State.ExitCode}}' order-api"
docker rm order-api >/dev/null

section "5. Way 2: build the jar inside the Dockerfile (one stage)"
timed "docker build -f Dockerfile.build-in-image -t order-api:2 ."
run "docker images order-api"

section "6. Change one line of code, then build again: way 2 (build in the image)"
sed -i 's/"customer", "Lan"/"customer", "Minh"/' src/main/java/com/moc/orderapi/InfoController.java
timed "docker build -f Dockerfile.build-in-image -t order-api:2 ."

section "7. Same changed line, build again with way 1 (Maven outside + copy the jar)"
timed "$BUILD_JAR"
timed "docker build -t order-api:1 ."

cp /tmp/InfoController.java.original src/main/java/com/moc/orderapi/InfoController.java
