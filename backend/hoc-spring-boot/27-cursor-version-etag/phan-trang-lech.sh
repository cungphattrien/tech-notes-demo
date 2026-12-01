#!/bin/bash
# So sánh phân trang theo số trang với phân trang theo con trỏ khi có đơn mới chen vào giữa hai lần gọi.
# Cần order-api đang chạy ở cổng 8081 (xem README). Mỗi lần chạy tạo thêm 2 đơn mới.
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"thu-ngan","password":"moc-dev-123"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
H="Authorization: Bearer $TOKEN"
ids() { grep -o '"id":[0-9]*' | cut -d: -f2 | tr '\n' ' '; echo; }
datDon() { echo -n "(đặt thêm một đơn: HTTP "; curl -s -X POST localhost:8081/orders -H "$H" -H "Content-Type: application/json" -d @dat-mon.json -o /dev/null -w "%{http_code}"; echo ")"; }

echo "== Theo số trang (page, size=5)"
echo -n "trang 0: "; curl -s "localhost:8081/orders/tom-tat?page=0&size=5" -H "$H" | ids
datDon
echo -n "trang 1: "; curl -s "localhost:8081/orders/tom-tat?page=1&size=5" -H "$H" | ids

echo "== Theo con trỏ (kichCo=5)"
TRANG=$(curl -s "localhost:8081/orders/trang?kichCo=5" -H "$H")
echo -n "trang đầu:  "; echo "$TRANG" | ids
CON_TRO=$(echo "$TRANG" | sed 's/.*"tiepTheo":"\([^"]*\)".*/\1/')
datDon
echo -n "trang sau:  "; curl -s "localhost:8081/orders/trang?kichCo=5&sau=$CON_TRO" -H "$H" | ids
