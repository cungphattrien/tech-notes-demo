#!/usr/bin/env bash
# Chạy toàn bộ kịch bản của tập này trên máy bạn (cần Docker Compose). Mỗi lệnh in với dấu $ rồi tới output thật.
# Trên Git Bash Windows: MSYS_NO_PATHCONV=1 để đường dẫn trong lệnh docker không bị đổi.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"

chay() { echo "\$ $*"; eval "$@" 2>&1; echo "[mã thoát $?]"; echo; }
do_gio() {
  echo "\$ $*"
  local t0 t1; t0=$(date +%s.%N)
  eval "$@" > /dev/null 2>&1
  t1=$(date +%s.%N)
  awk -v a="$t0" -v b="$t1" 'BEGIN{printf "-> mất %.1f giây\n\n", b-a}'
}
nhan() { echo; echo "################ $*"; }
cho_app() { for i in $(seq 1 90); do curl -sf http://localhost:8081/health >/dev/null && return 0; sleep 1; done; return 1; }

docker compose down -v >/dev/null 2>&1
docker compose -f compose.sai.yaml down -v >/dev/null 2>&1

nhan "1. Build image của app (dùng chung cho hai file compose)"
do_gio "docker compose build"

nhan "2. Bản thiếu: app không đợi PostgreSQL sẵn sàng (compose.sai.yaml)"
chay "docker compose -f compose.sai.yaml up -d"
sleep 25
chay "docker compose -f compose.sai.yaml ps -a --format 'table {{.Service}}\t{{.Status}}'"
chay "docker compose -f compose.sai.yaml logs app 2>&1 | grep -m 3 -E 'refused|Unable to obtain|FlywayException|Application run failed'"
docker compose -f compose.sai.yaml down -v >/dev/null 2>&1

nhan "3. Bản đúng: depends_on kèm healthcheck (compose.yaml)"
chay "docker compose up -d"
cho_app
chay "docker compose ps --format 'table {{.Service}}\t{{.Status}}\t{{.Ports}}'"
chay "curl -s http://localhost:8081/thong-tin"
chay "curl -s -X POST http://localhost:8081/don -H 'Content-Type: application/json; charset=utf-8' --data-binary @don-mau.json"
chay "curl -s http://localhost:8081/don"
chay "curl -s http://localhost:8081/luot-xem"
chay "curl -s http://localhost:8081/luot-xem"

nhan "4. Cấu hình đi vào app qua biến môi trường, và app gọi PostgreSQL, Redis bằng tên"
chay "docker compose exec app env | grep -E '^SPRING_' | sed 's/PASSWORD=.*/PASSWORD=***/'"
chay "docker compose exec app getent hosts postgres redis"

nhan "5. down không có -v: container bị xóa, nhưng volume của PostgreSQL còn"
chay "docker compose down"
chay "docker compose up -d"
cho_app
chay "curl -s http://localhost:8081/don"
chay "curl -s http://localhost:8081/luot-xem"

nhan "6. Dọn: down -v xóa cả volume"
chay "docker compose down -v"
