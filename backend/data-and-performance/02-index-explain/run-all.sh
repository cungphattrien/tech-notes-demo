#!/usr/bin/env bash
# Runs 00 → 06 in the moc-index-db container and prints the results. Needs `docker compose up -d` to be done and the data loaded (about 1 minute).
for f in experiments/0*.sql; do
  echo "=================== $f"
  docker exec -i moc-index-db psql -U moc -d moc -q < "$f" 2>&1 | grep -v NOTICE
done
