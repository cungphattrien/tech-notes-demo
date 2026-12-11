#!/bin/sh
# Push and pull a REAL image with docker, through the local registry localhost:5001 (not ECR). Needs docker and curl.
# The image is the order-api of the Docker episode (../04-docker-spring-boot); target/order-api-0.0.1-SNAPSHOT.jar must exist.
REG=localhost:5001
SHA=$(git rev-parse --short=7 HEAD 2>/dev/null || echo 0000000)
IMG=$REG/order-api:sha-$SHA

echo "=== 1. Build and tag by commit ==="
docker build -q -t $IMG ../04-docker-spring-boot > /dev/null && echo "built: $IMG"
docker tag $IMG $REG/order-api:latest

echo
echo "=== 2. Push to the registry ==="
docker push -q $IMG | tail -1
docker push -q $REG/order-api:latest | tail -1
echo "repositories in the registry: $(curl -s http://$REG/v2/_catalog)"
echo "tags of order-api: $(curl -s http://$REG/v2/order-api/tags/list)"

echo
echo "=== 3. Remove the image locally, then pull it back from the registry ==="
docker rmi -f $IMG $REG/order-api:latest > /dev/null
docker image inspect $IMG > /dev/null 2>&1 && echo "still present locally" || echo "locally: image is gone"
docker pull -q $IMG | tail -1
docker run -d --rm --name moc-order-api-ecr -p 8087:8080 $IMG > /dev/null
for i in $(seq 1 30); do curl -sf http://localhost:8087/health > /dev/null && break; sleep 1; done
echo "GET /health -> $(curl -s -o /dev/null -w '%{http_code}' http://localhost:8087/health)"
docker stop moc-order-api-ecr > /dev/null
