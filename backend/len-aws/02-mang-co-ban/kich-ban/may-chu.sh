#!/usr/bin/env bash
# Chạy trong container may-chu (root). Tạo chứng chỉ, dựng tường lửa, rồi bật các cổng để khách thử.
set -e
cd /certs
if [ ! -f ca.crt ]; then
  # CA riêng của demo (giống một tổ chức cấp chứng chỉ, nhưng chỉ tin trong bài này)
  openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes -days 30 \
    -keyout ca.key -out ca.crt -subj "/CN=Moc Demo CA" 2>/dev/null
  # Chứng chỉ của máy chủ: chỉ hợp lệ cho tên may-chu
  openssl req -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes \
    -keyout server.key -out server.csr -subj "/CN=may-chu" 2>/dev/null
  printf "subjectAltName=DNS:may-chu\n" > san.ext
  openssl x509 -req -in server.csr -CA ca.crt -CAkey ca.key -CAcreateserial \
    -days 30 -extfile san.ext -out server.crt 2>/dev/null
  chmod 644 ca.crt server.crt
fi
# Cổng 8081 bị tường lửa bỏ rơi gói tin (DROP), giống security group không mở cổng
iptables -A INPUT -p tcp --dport 8081 -j DROP
# 8080: ứng dụng HTTP. 8081: cùng ứng dụng nhưng bị chặn. 8082: không có ai lắng nghe.
su moc -c "PORT=8080 $JAVA_HOME/bin/java /home/moc/moc-app/MayChuMoc.java" &
su moc -c "PORT=8081 $JAVA_HOME/bin/java /home/moc/moc-app/MayChuMoc.java" &
# 8443: lớp TLS đứng trước ứng dụng (giống nginx hoặc load balancer gỡ TLS rồi chuyển HTTP thường vào ứng dụng)
socat OPENSSL-LISTEN:8443,reuseaddr,fork,cert=/certs/server.crt,key=/certs/server.key,verify=0 TCP:127.0.0.1:8080 &
wait
