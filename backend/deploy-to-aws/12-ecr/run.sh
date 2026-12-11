#!/bin/sh
# Runs both parts of the lab and cleans up. Needs docker and curl.
cd "$(dirname "$0")"
docker compose up -d moto registry > /dev/null 2>&1
for i in $(seq 1 40); do [ "$(docker inspect -f '{{.State.Health.Status}}' moc-moto-ecr 2>/dev/null)" = healthy ] && break; sleep 2; done
echo "##### Part 1: ECR simulated with moto (not AWS) #####"
docker compose --profile setup run --rm setup 2>&1 | grep -v "Container\|Network"
echo
echo "##### Part 2: push and pull a real image through a local registry (not ECR) #####"
sh push-image.sh
docker compose --profile setup down -v > /dev/null 2>&1
