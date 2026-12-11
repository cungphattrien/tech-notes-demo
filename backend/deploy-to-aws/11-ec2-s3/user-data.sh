#!/bin/bash
# user-data: runs once, as root, when the machine boots for the first time. Here the jar is copied from /artifact;
# on a real EC2 it is usually downloaded from S3 with the permissions of the instance profile.
set -e
export DEBIAN_FRONTEND=noninteractive
apt-get update -qq
apt-get install -y -qq openjdk-25-jre-headless curl > /dev/null
id moc >/dev/null 2>&1 || useradd --system --create-home moc
mkdir -p /opt/order-api
cp /artifact/order-api-0.0.1-SNAPSHOT.jar /opt/order-api/app.jar
chown -R moc:moc /opt/order-api
# on a real EC2 you should use a systemd unit; this container has no systemd, so run it in the background with nohup
su moc -s /bin/bash -c 'nohup java -jar /opt/order-api/app.jar > /home/moc/order-api.log 2>&1 &'
for i in $(seq 1 40); do
  curl -sf http://localhost:8080/health > /dev/null && break
  sleep 1
done
echo "java: $(java -version 2>&1 | head -1)"
echo "process runs as user: $(ps -o user= -C java)"
echo "GET /health -> $(curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/health)"
echo "GET /info -> $(curl -s http://localhost:8080/info)"
