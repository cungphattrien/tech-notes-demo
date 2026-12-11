#!/bin/sh
# Runs the whole lab. Needs docker. The db password is generated at run time and written to no file.
cd "$(dirname "$0")"
export DB_PASSWORD=$(date +%s%N | sha256sum | cut -c1-24)
docker compose up -d moto db > /dev/null 2>&1
for i in $(seq 1 40); do [ "$(docker inspect -f '{{.State.Health.Status}}' moc-fake-rds 2>/dev/null)" = healthy ] && break; sleep 2; done

docker compose --profile setup run --rm setup 2>&1 | grep -v "Container\|Network"

echo
echo "=== 3. The right way: the app fetches the secret at startup ==="
docker compose --profile app build app-correct > /dev/null 2>&1
docker compose --profile app run --rm app-correct 2>&1 | grep -v "Container\|Network"

echo
echo "=== 4. The wrong way: the password sits in the image ==="
docker compose --profile app build app-wrong > /dev/null 2>&1
docker compose --profile app run --rm app-wrong 2>&1 | grep -v "Container\|Network"

echo
echo "=== 5. Does the password leak out of the image? ==="
for I in moc/order-api-secret-at-startup moc/order-api-password-in-image; do
  N=$(docker history --no-trunc --format '{{.CreatedBy}}' $I | grep -c "$DB_PASSWORD")
  E=$(docker inspect -f '{{json .Config.Env}}' $I | grep -c "$DB_PASSWORD")
  echo "$I: lines containing the password in docker history: $N; in the image Env config: $E"
done

docker compose --profile setup --profile app down -v > /dev/null 2>&1
docker rmi moc/order-api-secret-at-startup moc/order-api-password-in-image > /dev/null 2>&1
