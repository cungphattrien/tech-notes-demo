#!/bin/sh
# Chạy sau khi `docker compose up -d` đã xong và app đã khởi động. Cần curl.
APP=http://localhost:8084
json() { sed "s/.*\"$1\":\"\([^\"]*\)\".*/\1/"; }   # lấy giá trị một trường chuỗi của JSON phẳng
ma() { curl -s -o /dev/null -w "%{http_code}" "$@"; }   # chỉ in mã HTTP
printf 'giả vờ đây là bytes của một tấm ảnh JPEG' > /tmp/anh-mon.jpg

echo "=== 1. Xin URL tải lên (hiệu lực 60 giây, loại image/jpeg) ==="
R=$(curl -s -X POST "$APP/api/anh/url-tai-len?loai=image/jpeg&giay=60")
KHOA=$(echo "$R" | json khoa); URL=$(echo "$R" | json url | sed 's/\\u0026/\&/g')
echo "khóa đối tượng: $KHOA"
echo "URL bắt đầu bằng: $(echo "$URL" | cut -d'?' -f1)"
echo "tham số trong URL: $(echo "$URL" | cut -d'?' -f2 | tr '&' '\n' | cut -d= -f1 | tr '\n' ' ')"

echo
echo "=== 2. Tải ảnh lên thẳng kho file bằng URL đó (không đi qua ứng dụng) ==="
echo "PUT đúng loại: HTTP $(ma -X PUT -H "Content-Type: image/jpeg" --data-binary @/tmp/anh-mon.jpg "$URL")"

echo
echo "=== 3. Xem ảnh: bucket riêng tư, chỉ URL ký sẵn mới xem được ==="
echo "GET không có chữ ký: HTTP $(ma "http://localhost:8333/moc-anh-mon/$KHOA")"
V=$(curl -s "$APP/api/anh/url-xem?khoa=$KHOA&giay=60" | json url | sed 's/\\u0026/\&/g')
echo "GET bằng URL ký sẵn: HTTP $(curl -s -o /tmp/anh-tai-ve.jpg -w "%{http_code}" "$V")"
cmp -s /tmp/anh-mon.jpg /tmp/anh-tai-ve.jpg && echo "nội dung tải về giống hệt file đã tải lên"

echo
echo "=== 4. Những cách làm sai thì bị từ chối ==="
echo "đổi loại nội dung (image/png thay vì image/jpeg): HTTP $(ma -X PUT -H "Content-Type: image/png" --data-binary @/tmp/anh-mon.jpg "$URL")"
KHAC=$(echo "$URL" | sed "s#anh-mon/[^?]*#anh-mon/khac.jpg#")
echo "đổi tên đối tượng trong URL: HTTP $(ma -X PUT -H "Content-Type: image/jpeg" --data-binary @/tmp/anh-mon.jpg "$KHAC")"
R2=$(curl -s -X POST "$APP/api/anh/url-tai-len?loai=image/jpeg&giay=2")
U2=$(echo "$R2" | json url | sed 's/\\u0026/\&/g')
sleep 4
echo "URL hết hạn (hiệu lực 2 giây, chờ 4 giây): HTTP $(ma -X PUT -H "Content-Type: image/jpeg" --data-binary @/tmp/anh-mon.jpg "$U2")"
