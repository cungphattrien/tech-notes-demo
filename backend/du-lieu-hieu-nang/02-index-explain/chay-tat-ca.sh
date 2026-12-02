#!/usr/bin/env bash
# Chạy 00 → 06 trong container moc-index-db và in kết quả. Cần `docker compose up -d` xong và đợi nạp dữ liệu (khoảng 1 phút).
for f in thu/0*.sql; do
  echo "=================== $f"
  docker exec -i moc-index-db psql -U moc -d moc -q < "$f" 2>&1 | grep -v NOTICE
done
