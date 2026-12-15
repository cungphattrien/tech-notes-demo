#!/usr/bin/env bash
# Runs both shapes one after the other and prints the measurements. Needs only Docker.
set -euo pipefail
cd "$(dirname "$0")"

echo "== Shape A: monolith (1 app container + PostgreSQL) =="
docker compose --profile monolith up -d --build --wait postgres monolith
docker compose --profile bench run --rm bench monolith http://monolith:8080
echo "-- memory (docker stats, after the run)"
docker stats --no-stream --format '{{.Name}}: {{.MemUsage}}' moc-shapes-monolith moc-shapes-postgres
docker compose --profile monolith --profile split --profile bench down -v

echo
echo "== Shape B: three services (order, inventory, payment) + PostgreSQL =="
docker compose --profile split up -d --build --wait postgres order inventory payment
docker compose --profile bench run --rm bench split http://order:8081
echo "-- memory (docker stats, after the run)"
docker stats --no-stream --format '{{.Name}}: {{.MemUsage}}' moc-shapes-order moc-shapes-inventory moc-shapes-payment moc-shapes-postgres
docker compose --profile monolith --profile split --profile bench down -v
