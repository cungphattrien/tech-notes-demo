#!/bin/bash
# user-data: chạy một lần, bằng root, khi máy khởi động lần đầu. Ở đây bản jar được chép từ /artifact;
# trên EC2 thật nó thường được tải từ S3 bằng quyền của instance profile.
set -e
export DEBIAN_FRONTEND=noninteractive
apt-get update -qq
apt-get install -y -qq openjdk-25-jre-headless curl > /dev/null
id moc >/dev/null 2>&1 || useradd --system --create-home moc
mkdir -p /opt/order-api
cp /artifact/order-api-0.0.1-SNAPSHOT.jar /opt/order-api/app.jar
chown -R moc:moc /opt/order-api
# trên EC2 thật nên dùng một unit systemd; container này không có systemd nên chạy nền bằng nohup
su moc -s /bin/bash -c 'nohup java -jar /opt/order-api/app.jar > /home/moc/order-api.log 2>&1 &'
for i in $(seq 1 40); do
  curl -sf http://localhost:8080/health > /dev/null && break
  sleep 1
done
echo "java: $(java -version 2>&1 | head -1)"
echo "tiến trình chạy bằng người dùng: $(ps -o user= -C java)"
echo "GET /health -> $(curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/health)"
echo "GET /thong-tin -> $(curl -s http://localhost:8080/thong-tin)"
