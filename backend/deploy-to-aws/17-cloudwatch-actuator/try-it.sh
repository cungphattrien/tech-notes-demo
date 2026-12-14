#!/usr/bin/env bash
# Starts Redis and the app, then stops Redis and shows what the three health endpoints answer. Needs Docker and curl. Run: bash try-it.sh
set -u
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1
BASE=http://localhost:8083

code() { curl -s -o /dev/null -w '%{http_code}' --max-time 5 "$BASE$1"; }
show() {
  printf '  %-34s %s\n' "/actuator/health"           "$(code /actuator/health)"
  printf '  %-34s %s\n' "/actuator/health/liveness"  "$(code /actuator/health/liveness)"
  printf '  %-34s %s\n' "/actuator/health/readiness" "$(code /actuator/health/readiness)"
  printf '  %-34s %s\n' "/orders/next"               "$(code /orders/next)"
}

docker compose up -d redis app >/dev/null 2>&1
printf 'waiting for the app'
for i in $(seq 1 90); do [ "$(code /actuator/health/liveness)" = 200 ] && break; printf .; sleep 2; done; echo

echo "=== 1. Redis is up: status code of each endpoint ==="
show
echo "  readiness body: $(curl -s $BASE/actuator/health/readiness)"
curl -s $BASE/orders/next >/dev/null; curl -s $BASE/orders/next >/dev/null

echo
echo "=== 2. Redis stopped (docker stop) ==="
docker stop moc-health-redis >/dev/null
sleep 2
show
echo "  readiness body: $(curl -s --max-time 5 $BASE/actuator/health/readiness)"

echo
echo "=== 3. Redis started again: how long until readiness is UP? ==="
docker start moc-health-redis >/dev/null
start=$(date +%s)
until [ "$(code /actuator/health/readiness)" = 200 ]; do sleep 1; done
echo "  readiness answered 200 again after about $(( $(date +%s) - start )) seconds; the app was never restarted"
show

echo
echo "=== 4. One log line of the app, as written to the console (this is what the awslogs driver sends to CloudWatch Logs) ==="
docker logs moc-health-app 2>&1 | grep '"created order' | head -1 | tee app-log-line.json
