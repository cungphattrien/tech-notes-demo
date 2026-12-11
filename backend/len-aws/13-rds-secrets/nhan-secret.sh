#!/bin/sh
# Giống việc order-api đọc secret lúc khởi động: lấy JSON từ Secrets Manager, nối database, in người dùng đang nối.
SECRET=$(aws secretsmanager get-secret-value --secret-id order-api/db --query SecretString --output text)
export PGHOST=$(echo "$SECRET" | jq -r .host) PGPORT=$(echo "$SECRET" | jq -r .port) \
       PGDATABASE=$(echo "$SECRET" | jq -r .dbname) PGUSER=$(echo "$SECRET" | jq -r .username) \
       PGPASSWORD=$(echo "$SECRET" | jq -r .password)
echo "đã lấy secret order-api/db, nối tới $PGHOST:$PGPORT/$PGDATABASE bằng người dùng $PGUSER"
psql -tA -c "SELECT 'nối được: current_user=' || current_user"
