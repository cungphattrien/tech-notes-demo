#!/bin/sh
# Chạy toàn bộ lab. Cần docker. Mật khẩu của db được sinh ngẫu nhiên lúc chạy, không ghi vào file nào.
cd "$(dirname "$0")"
export DB_PASSWORD=$(date +%s%N | sha256sum | cut -c1-24)
docker compose up -d moto db > /dev/null 2>&1
for i in $(seq 1 40); do [ "$(docker inspect -f '{{.State.Health.Status}}' moc-rds-gia 2>/dev/null)" = healthy ] && break; sleep 2; done

docker compose --profile thu run --rm thu 2>&1 | grep -v "Container\|Network"

echo
echo "=== 3. Cách đúng: app lấy secret lúc khởi động ==="
docker compose --profile app build app-dung > /dev/null 2>&1
docker compose --profile app run --rm app-dung 2>&1 | grep -v "Container\|Network"

echo
echo "=== 4. Cách sai: mật khẩu nằm trong image ==="
docker compose --profile app build app-sai > /dev/null 2>&1
docker compose --profile app run --rm app-sai 2>&1 | grep -v "Container\|Network"

echo
echo "=== 5. Mật khẩu có lộ ra khỏi image không? ==="
for I in moc/order-api-secret-luc-chay moc/order-api-mat-khau-trong-image; do
  N=$(docker history --no-trunc --format '{{.CreatedBy}}' $I | grep -c "$DB_PASSWORD")
  E=$(docker inspect -f '{{json .Config.Env}}' $I | grep -c "$DB_PASSWORD")
  echo "$I: dòng chứa mật khẩu trong docker history: $N; trong cấu hình Env của image: $E"
done

docker compose --profile thu --profile app down -v > /dev/null 2>&1
docker rmi moc/order-api-secret-luc-chay moc/order-api-mat-khau-trong-image > /dev/null 2>&1
