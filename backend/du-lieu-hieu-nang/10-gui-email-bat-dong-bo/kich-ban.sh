#!/bin/sh
# Chạy sau khi `docker compose up -d` đã xong và app đã khởi động. Cần curl.
APP=http://localhost:8083
MAIL=http://localhost:8026
goi()      { curl -s -o /dev/null -w "%{http_code} %{time_total}" -X POST "$1"; }
dem_thu()  { curl -s $MAIL/api/v1/messages | sed 's/.*"messages_count":\([0-9]*\).*/\1/'; }
dem_hang() { docker exec moc-email-rabbit rabbitmqctl list_queues -q name messages | grep "^$1\s" | cut -f2; }

curl -s -X DELETE $MAIL/api/v1/messages > /dev/null
echo "=== 1. Gửi email ngay trong request (máy chủ email chậm 2 giây) ==="
set -- $(goi "$APP/api/don/dong-bo?email=an@moc.vn&mon=ca-phe-sua")
echo "đồng bộ: HTTP $1, khách chờ $2 giây"
echo
echo "=== 2. Bỏ việc vào hàng đợi rồi trả lời ngay ==="
set -- $(goi "$APP/api/don/bat-dong-bo?email=binh@moc.vn&mon=tra-dao")
echo "bất đồng bộ: HTTP $1, khách chờ $2 giây"
sleep 4
echo "thư trong Mailpit sau 4 giây: $(dem_thu) (1 thư từ cách đồng bộ, 1 thư từ hàng đợi)"
echo
echo "=== 3. Email lỗi hai lần đầu rồi gửi được (thu-lai): retry cứu được ==="
set -- $(goi "$APP/api/don/bat-dong-bo?email=thu-lai@moc.vn&mon=banh-mi")
echo "HTTP $1, khách chờ $2 giây"
sleep 12
echo "thư trong Mailpit: $(dem_thu); hàng email.gui.chet: $(dem_hang email.gui.chet)"
echo
echo "=== 4. Email luôn lỗi (loi): hết 3 lần thử thì sang hàng đợi chết ==="
set -- $(goi "$APP/api/don/bat-dong-bo?email=loi@moc.vn&mon=tra-sua")
echo "HTTP $1, khách chờ $2 giây"
sleep 20
echo "hàng email.gui: $(dem_hang email.gui); hàng email.gui.chet: $(dem_hang email.gui.chet); thư trong Mailpit: $(dem_thu)"
echo
echo "=== 5. Xem tin nằm trong hàng đợi chết (ack_requeue_true: xem xong tin vẫn ở lại) ==="
curl -s -u guest:guest -H "content-type: application/json" -X POST http://localhost:15674/api/queues/%2F/email.gui.chet/get \
  -d '{"count":1,"ackmode":"ack_requeue_true","encoding":"auto"}' \
  | sed 's/.*"x-first-death-queue":"\([^"]*\)".*"x-first-death-reason":"\([^"]*\)".*"payload":"\([^"]*\)".*/nội dung: \3 | hàng đợi gốc: \1 | lý do: \2/'
