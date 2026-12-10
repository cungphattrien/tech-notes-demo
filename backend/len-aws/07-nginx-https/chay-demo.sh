#!/usr/bin/env bash
# Chạy toàn bộ kịch bản của tập này trên máy bạn (cần Docker Compose). Mỗi lệnh in với dấu $ rồi tới output thật.
# Trên Git Bash Windows: MSYS_NO_PATHCONV=1 để đường dẫn trong lệnh docker không bị đổi.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"

chay() { echo "\$ $*"; eval "$@" 2>&1; echo "[mã thoát $?]"; echo; }
nhan() { echo; echo "################ $*"; }
cho_app() { for i in $(seq 1 90); do curl -sf --cacert chung-chi/ca.crt https://localhost:8443/health >/dev/null && return 0; sleep 1; done; return 1; }

docker compose down >/dev/null 2>&1
[ -f chung-chi/ca.crt ] || bash tao-chung-chi.sh > /dev/null

nhan "1. Chạy nginx và ứng dụng; chỉ nginx mở cổng ra máy"
docker compose build -q > /dev/null 2>&1
docker compose up -d > /dev/null 2>&1
cho_app
chay "docker compose ps --format 'table {{.Service}}\t{{.Status}}\t{{.Ports}}'"
chay "curl -sS --connect-timeout 3 http://localhost:8081/health"

nhan "2. HTTP chuyển sang HTTPS"
chay "curl -si http://localhost:8080/health"

nhan "3. HTTPS: chưa tin CA, rồi tin CA của demo"
chay "curl -sS https://localhost:8443/health 2>&1 | head -n 1"
chay "curl -sS --cacert chung-chi/ca.crt https://localhost:8443/health"
chay "curl -sv --cacert chung-chi/ca.crt https://localhost:8443/health 2>&1 | grep -iE 'SSL connection|subject:|issuer:|^< HTTP|^< strict-transport'"

nhan "4. Ứng dụng thấy gì: khi bỏ qua header X-Forwarded-* (none) và khi tin chúng (framework)"
chay "curl -s --cacert chung-chi/ca.crt https://localhost:8443/ai-goi"
FORWARD_HEADERS=framework docker compose up -d app > /dev/null 2>&1
cho_app
chay "curl -s --cacert chung-chi/ca.crt https://localhost:8443/ai-goi"

nhan "5a. Ứng dụng bị dừng hẳn: nginx trả lỗi gì"
docker compose stop app > /dev/null 2>&1
chay "curl -si --cacert chung-chi/ca.crt https://localhost:8443/health | head -n 1"
chay "docker compose logs nginx 2>&1 | grep '\[error\]' | tail -n 1"
docker compose start app > /dev/null 2>&1
cho_app

nhan "5b. Ứng dụng đang khởi động lại: mã trả về mỗi nửa giây cho tới khi ứng dụng sẵn sàng"
docker compose restart app > /dev/null 2>&1 &
sleep 1
echo '$ docker compose restart app, rồi gọi https://localhost:8443/health mỗi nửa giây'
printf 'mã trả về: '
for i in $(seq 1 60); do
  ma=$(curl -s -o /dev/null -w '%{http_code}' --cacert chung-chi/ca.crt https://localhost:8443/health)
  printf '%s ' "$ma"
  [ "$ma" = 200 ] && break
  sleep 0.5
done
echo; echo
wait
chay "docker compose logs nginx 2>&1 | grep 'Connection refused' | tail -n 1"

nhan "6. Ứng dụng trả lời quá chậm (nginx chờ tối đa 2 giây)"
chay "curl -si --cacert chung-chi/ca.crt -w '\n(mat %{time_total} giay)\n' 'https://localhost:8443/cham?giay=5' | grep -E '^HTTP|mat '"
chay "curl -s --cacert chung-chi/ca.crt 'https://localhost:8443/cham?giay=1'"
chay "docker compose logs nginx 2>&1 | grep 'timed out' | tail -n 1"

nhan "7. Dọn"
docker compose down > /dev/null 2>&1
