#!/usr/bin/env bash
# Runs the whole script of this part on your machine (needs Docker Compose). Every command is printed with a $ and then comes the real output.
# On Git Bash for Windows: MSYS_NO_PATHCONV=1 so the paths in docker commands are not rewritten.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"

run() { echo "\$ $*"; eval "$@" 2>&1; echo "[exit code $?]"; echo; }
timed() {
  echo "\$ $*"
  local t0 t1; t0=$(date +%s.%N)
  eval "$@" > /dev/null 2>&1
  t1=$(date +%s.%N)
  awk -v a="$t0" -v b="$t1" 'BEGIN{printf "-> took %.1f seconds\n\n", b-a}'
}
section() { echo; echo "################ $*"; }
wait_for_app() { for i in $(seq 1 90); do curl -sf http://localhost:8081/health >/dev/null && return 0; sleep 1; done; return 1; }

docker compose down -v >/dev/null 2>&1
docker compose -f compose.wrong.yaml down -v >/dev/null 2>&1

section "1. Build the image of app (shared by the two compose files)"
timed "docker compose build"

section "2. The wrong version: app does not wait until PostgreSQL is ready (compose.wrong.yaml)"
run "docker compose -f compose.wrong.yaml up -d"
sleep 25
run "docker compose -f compose.wrong.yaml ps -a --format 'table {{.Service}}\t{{.Status}}'"
run "docker compose -f compose.wrong.yaml logs app 2>&1 | grep -m 3 -E 'refused|Unable to obtain|FlywayException|Application run failed'"
docker compose -f compose.wrong.yaml down -v >/dev/null 2>&1

section "3. The right version: depends_on with a healthcheck (compose.yaml)"
run "docker compose up -d"
wait_for_app
run "docker compose ps --format 'table {{.Service}}\t{{.Status}}\t{{.Ports}}'"
run "curl -s http://localhost:8081/info"
run "curl -s -X POST http://localhost:8081/orders -H 'Content-Type: application/json; charset=utf-8' --data-binary @sample-order.json"
run "curl -s http://localhost:8081/orders"
run "curl -s http://localhost:8081/page-views"
run "curl -s http://localhost:8081/page-views"

section "4. The configuration enters the app through environment variables, and the app calls PostgreSQL and Redis by name"
run "docker compose exec app env | grep -E '^SPRING_' | sed 's/PASSWORD=.*/PASSWORD=***/'"
run "docker compose exec app getent hosts postgres redis"

section "5. down without -v: the containers are deleted, but the PostgreSQL volume stays"
run "docker compose down"
run "docker compose up -d"
wait_for_app
run "curl -s http://localhost:8081/orders"
run "curl -s http://localhost:8081/page-views"

section "6. Clean up: down -v deletes the volume too"
run "docker compose down -v"
