#!/usr/bin/env bash
# Chạy API có giới hạn tốc độ (5 request mỗi 10 giây cho mỗi khóa) rồi gọi bằng curl. Mỗi lệnh in với dấu $ rồi tới output thật.
# Cần Docker. Trên Git Bash Windows: MSYS_NO_PATHCONV=1 để đường dẫn trong lệnh docker không bị đổi.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"

chay() { echo "\$ $*"; eval "$@" 2>&1; echo "[mã thoát $?]"; echo; }
nhan() { echo; echo "################ $*"; }
# In gọn: mã trạng thái và các header giới hạn tốc độ của một lần gọi
goi() { curl -si "$@" http://localhost:8082/api/mon | grep -iE '^HTTP/|^X-RateLimit|^Retry-After' | tr -d '\r' | tr '\n' ' '; echo; }

docker compose down >/dev/null 2>&1
docker compose --profile app up -d app >/dev/null 2>&1
for i in $(seq 1 120); do curl -sf http://localhost:8082/health >/dev/null && break; sleep 1; done
# Gọi khởi động một lần bằng khóa khác để kết nối Redis đầu tiên (chậm hơn 300 ms) không lẫn vào phép đo, rồi xóa sạch Redis
curl -s -o /dev/null -H 'X-Api-Key: khoi-dong' http://localhost:8082/api/mon
sleep 1
docker exec moc-gioihan-redis redis-cli FLUSHALL >/dev/null

nhan "1. Gọi liên tiếp 7 lần (giới hạn 5 request mỗi 10 giây, khóa là địa chỉ người gọi)"
for i in 1 2 3 4 5 6 7; do echo -n "lần $i: "; goi; done

nhan "2. Nội dung câu trả lời khi bị chặn"
chay "curl -si http://localhost:8082/api/mon | sed -n '1p;/^Retry-After/p;/^{/p' | tr -d '\r'"

nhan "3. Người gọi khác (API key khác) không bị ảnh hưởng"
echo -n 'khóa khach-b, lần 1: '; goi -H 'X-Api-Key: khach-b'
echo -n 'khóa khach-b, lần 2: '; goi -H 'X-Api-Key: khach-b'
echo -n 'địa chỉ mặc định, vẫn bị chặn: '; goi

nhan "4. Đợi hết thời gian Retry-After rồi gọi lại"
sleep 11
echo -n 'sau 11 giây: '; goi

nhan "5. Redis ngừng trả lời: API vẫn chạy (mở cửa), kèm header báo đã bỏ qua giới hạn"
docker compose stop redis >/dev/null 2>&1
chay "curl -si -w '\n(mat %{time_total} giay)\n' http://localhost:8082/api/mon | grep -iE '^HTTP/|^X-RateLimit|mat ' | tr -d '\r'"
docker compose start redis >/dev/null 2>&1

docker compose down >/dev/null 2>&1
