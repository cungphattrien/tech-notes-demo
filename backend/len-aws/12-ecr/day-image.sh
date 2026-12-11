#!/bin/sh
# Đẩy và kéo image THẬT bằng docker, qua registry cục bộ localhost:5001 (không phải ECR). Cần docker và curl.
# Image là order-api của tập Docker (../04-docker-spring-boot); cần có target/order-api-0.0.1-SNAPSHOT.jar.
REG=localhost:5001
SHA=$(git rev-parse --short=7 HEAD 2>/dev/null || echo 0000000)
IMG=$REG/order-api:sha-$SHA

echo "=== 1. Build và gắn tag theo commit ==="
docker build -q -t $IMG ../04-docker-spring-boot > /dev/null && echo "đã build: $IMG"
docker tag $IMG $REG/order-api:latest

echo
echo "=== 2. Đẩy lên registry ==="
docker push -q $IMG | tail -1
docker push -q $REG/order-api:latest | tail -1
echo "repository trong registry: $(curl -s http://$REG/v2/_catalog)"
echo "các tag của order-api: $(curl -s http://$REG/v2/order-api/tags/list)"

echo
echo "=== 3. Xóa image trên máy rồi kéo lại từ registry ==="
docker rmi -f $IMG $REG/order-api:latest > /dev/null
docker image inspect $IMG > /dev/null 2>&1 && echo "vẫn còn trên máy" || echo "trên máy: không còn image"
docker pull -q $IMG | tail -1
docker run -d --rm --name moc-order-api-ecr -p 8087:8080 $IMG > /dev/null
for i in $(seq 1 30); do curl -sf http://localhost:8087/health > /dev/null && break; sleep 1; done
echo "GET /health -> $(curl -s -o /dev/null -w '%{http_code}' http://localhost:8087/health)"
docker stop moc-order-api-ecr > /dev/null
