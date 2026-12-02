#!/usr/bin/env bash
# Chạy toàn bộ kịch bản của tập này trên máy bạn (cần Docker). Mỗi lệnh in với dấu $ rồi tới output thật.
# Trên Git Bash Windows: đặt MSYS_NO_PATHCONV=1 để đường dẫn trong lệnh docker không bị đổi, và dùng pwd -W cho đường dẫn gắn volume.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"
AQUI="$(pwd -W 2>/dev/null || pwd)"

chay() { echo "\$ $*"; eval "$@" 2>&1; echo "[mã thoát $?]"; echo; }
# Chạy một lệnh (bỏ output cho gọn) và in số giây nó mất
do_gio() {
  echo "\$ $*"
  local t0 t1; t0=$(date +%s.%N)
  eval "$@" > /dev/null 2>&1
  local rc=$?
  t1=$(date +%s.%N)
  awk -v a="$t0" -v b="$t1" 'BEGIN{printf "-> mất %.1f giây\n\n", b-a}'
}
nhan() { echo; echo "################ $*"; }

docker rm -f order-api >/dev/null 2>&1
docker rmi -f order-api:1 order-api:2 >/dev/null 2>&1
docker volume rm -f moc-m2-demo >/dev/null 2>&1
docker builder prune -af >/dev/null 2>&1   # xóa cache build để số đo "lần đầu" là số thật
cp src/main/java/vn/moc/orderapi/ThongTinController.java /tmp/ThongTinController.java.goc

nhan "1. Build jar bằng Maven trong container (volume moc-m2-demo giữ thư viện tải về)"
BUILD_JAR="docker run --rm -v \"$AQUI\":/app -v moc-m2-demo:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn -q package -DskipTests"
do_gio "$BUILD_JAR"
chay "ls -l target/order-api-0.0.1-SNAPSHOT.jar"

nhan "2. Build image từ Dockerfile (cách 1: chép jar vào)"
do_gio "docker build -t order-api:1 ."
chay "docker images order-api:1"
chay "docker history order-api:1"

nhan "3. Chạy container: ánh xạ cổng 8081 của máy sang 8080 trong container, truyền tên quán qua biến môi trường"
chay "docker run -d --name order-api -p 8081:8080 -e MOC_TEN_QUAN='Mộc Sài Gòn' order-api:1"
until curl -sf http://localhost:8081/health >/dev/null; do sleep 1; done
chay "curl -s http://localhost:8081/health"
chay "curl -s http://localhost:8081/thong-tin"
chay "curl -s http://localhost:8081/don/7"
chay "docker ps --filter name=order-api --format 'table {{.Names}}\t{{.Image}}\t{{.Ports}}\t{{.Status}}'"
chay "docker logs order-api 2>&1 | tail -n 4"
chay "docker exec order-api hostname"

nhan "4. Dừng container"
do_gio "docker stop order-api"
chay "docker inspect -f 'mã thoát của container: {{.State.ExitCode}}' order-api"
docker rm order-api >/dev/null

nhan "5. Cách 2: build jar ngay trong Dockerfile (một giai đoạn)"
do_gio "docker build -f Dockerfile.build-trong-image -t order-api:2 ."
chay "docker images order-api"

nhan "6. Sửa một dòng code rồi build lại: cách 2 (build trong image)"
sed -i 's/"khach", "Lan"/"khach", "Minh"/' src/main/java/vn/moc/orderapi/ThongTinController.java
do_gio "docker build -f Dockerfile.build-trong-image -t order-api:2 ."

nhan "7. Cũng sửa dòng đó, build lại cách 1 (Maven ngoài + chép jar)"
do_gio "$BUILD_JAR"
do_gio "docker build -t order-api:1 ."

cp /tmp/ThongTinController.java.goc src/main/java/vn/moc/orderapi/ThongTinController.java
