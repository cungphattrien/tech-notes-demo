#!/usr/bin/env bash
# Gõ lệnh Redis bằng redis-cli trong container moc-redis. Chạy từ thư mục 06-redis-co-ban sau `docker compose up -d redis`.
# --raw để redis-cli in tiếng Việt đúng chữ thay vì mã thoát. Mỗi lệnh in với dấu ">" rồi tới câu trả lời.
rc() {
  local hien=""
  for a in "$@"; do case "$a" in *\ *) hien+=" \"$a\"" ;; *) hien+=" $a" ;; esac; done
  echo ">$hien"
  docker exec moc-redis redis-cli --raw "$@"
}
nhan() { echo; echo "--- $*"; }

docker exec moc-redis redis-cli FLUSHALL > /dev/null   # bắt đầu từ Redis trống

nhan "Kết nối và phiên bản"
rc PING
echo "> INFO server (dòng redis_version)"
docker exec moc-redis sh -c "redis-cli INFO server | grep redis_version"

nhan "String: giá trị đơn giản và bộ đếm"
rc SET mon:1:ten "Cà phê sữa"
rc GET mon:1:ten
rc SET banh-flan:ton 10
rc DECR banh-flan:ton
rc DECRBY banh-flan:ton 3
rc GET banh-flan:ton

nhan "Thời gian sống (TTL): khóa tự biến mất"
rc SET gio-hang:lan "2 ly cà phê sữa" EX 3
rc TTL gio-hang:lan
sleep 4
rc GET gio-hang:lan
rc TTL gio-hang:lan

nhan "Hash: một đối tượng nhiều trường"
rc HSET don:1 khach Lan mon "Cà phê sữa" so_luong 2
rc HGETALL don:1
rc HINCRBY don:1 so_luong 1
rc HGET don:1 so_luong

nhan "List: hàng đợi vào trước ra trước"
rc RPUSH hang-doi:email "gửi email đơn 1" "gửi email đơn 2"
rc LPOP hang-doi:email
rc LLEN hang-doi:email

nhan "Set: tập hợp không trùng"
rc SADD khach:mua-banh-flan Lan Minh Lan
rc SCARD khach:mua-banh-flan
rc SISMEMBER khach:mua-banh-flan Lan
rc SISMEMBER khach:mua-banh-flan Hoa

nhan "Sorted set: xếp hạng theo điểm"
rc ZADD top-mon 4108 "Bánh flan" 3900 "Cà phê sữa" 4108 "Bánh mì que" 2750 "Trà đào"
rc ZREVRANGE top-mon 0 2 WITHSCORES

nhan "Liệt kê khóa: dùng SCAN, không dùng KEYS trên máy thật"
rc SCAN 0 MATCH "don:*"
