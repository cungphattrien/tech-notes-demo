#!/usr/bin/env bash
# Chạy toàn bộ kịch bản của tập này trên máy bạn (cần Docker). Mỗi lệnh in với dấu $ rồi tới output thật.
# Trên Git Bash Windows: MSYS_NO_PATHCONV=1 để đường dẫn trong lệnh docker không bị đổi, pwd -W cho đường dẫn gắn volume.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"
AQUI="$(pwd -W 2>/dev/null || pwd)"
GOC=src/main/java/vn/moc/orderapi/ThongTinController.java

chay() { echo "\$ $*"; eval "$@" 2>&1; echo "[mã thoát $?]"; echo; }
# Chạy một lệnh (bỏ output cho gọn) và in số giây nó mất
do_gio() {
  echo "\$ $*"
  local t0 t1; t0=$(date +%s.%N)
  eval "$@" > /dev/null 2>&1
  t1=$(date +%s.%N)
  awk -v a="$t0" -v b="$t1" 'BEGIN{printf "-> mất %.1f giây\n\n", b-a}'
}
nhan() { echo; echo "################ $*"; }
lop() { docker inspect -f '{{range .RootFS.Layers}}{{println .}}{{end}}' "$1"; }   # mã băm từng lớp của image
so_lop_doi() { diff <(echo "$1") <(echo "$2") | grep -c '^>'; }

for t in hai-giai-doan cache-thu-vien layered; do docker rmi -f order-api:$t >/dev/null 2>&1; done
docker rm -f order-api >/dev/null 2>&1
docker volume rm -f moc-m2-demo >/dev/null 2>&1
rm -rf target
cp "$GOC" /tmp/ThongTinController.java.goc

nhan "1. Image nền: JDK và JRE"
docker pull -q eclipse-temurin:25-jre >/dev/null 2>&1
chay "docker images eclipse-temurin"

nhan "2. Build jar để xem các lớp mà Spring Boot tách được (Maven trong container)"
do_gio "docker run --rm -v \"$AQUI\":/app -v moc-m2-demo:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn -q package -DskipTests"
chay "docker run --rm -v \"$AQUI/target\":/t eclipse-temurin:25-jre java -Djarmode=tools -jar /t/order-api-0.0.1-SNAPSHOT.jar list-layers"

nhan "3. Ba Dockerfile, mỗi cái build lần đầu (xóa cache build trước mỗi lần)"
docker builder prune -af >/dev/null 2>&1
do_gio "docker build -f Dockerfile.1-hai-giai-doan -t order-api:hai-giai-doan ."
docker builder prune -af >/dev/null 2>&1
do_gio "docker build -f Dockerfile.2-cache-thu-vien -t order-api:cache-thu-vien ."
docker builder prune -af >/dev/null 2>&1
do_gio "docker build -f Dockerfile.3-layered-jar -t order-api:layered ."
chay "docker images order-api"

nhan "4. Các lớp của image layered (từ trên xuống: lớp của mình trước)"
chay "docker history --format 'table {{.Size}}\t{{.CreatedBy}}' order-api:layered | head -n 9"

nhan "5. Sửa một dòng code rồi build lại cả ba (lần này giữ cache)"
LOP_2=$(lop order-api:cache-thu-vien); LOP_3=$(lop order-api:layered)
sed -i 's/"khach", "Lan"/"khach", "Minh"/' "$GOC"
do_gio "docker build -f Dockerfile.1-hai-giai-doan -t order-api:hai-giai-doan ."
do_gio "docker build -f Dockerfile.2-cache-thu-vien -t order-api:cache-thu-vien ."
do_gio "docker build -f Dockerfile.3-layered-jar -t order-api:layered ."
echo "Số lớp của image đổi sau khi sửa một dòng code:"
echo "  cache-thu-vien: $(so_lop_doi "$LOP_2" "$(lop order-api:cache-thu-vien)") lớp"
echo "  layered       : $(so_lop_doi "$LOP_3" "$(lop order-api:layered)") lớp"
echo
chay "docker history --format 'table {{.Size}}\t{{.CreatedBy}}' order-api:layered | head -n 6"

nhan "6. Chạy image layered"
chay "docker run -d --name order-api -p 8081:8080 order-api:layered"
until curl -sf http://localhost:8081/health >/dev/null; do sleep 1; done
chay "curl -s http://localhost:8081/thong-tin"
chay "docker exec order-api id -un"
chay "docker stop order-api"
docker rm order-api >/dev/null

cp /tmp/ThongTinController.java.goc "$GOC"
