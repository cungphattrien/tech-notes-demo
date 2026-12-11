#!/usr/bin/env bash
# Runs the whole script of this part on your machine (needs Docker Compose). Every command is printed with a $ and then comes the real output.
# On Git Bash for Windows: MSYS_NO_PATHCONV=1 so the paths in docker commands are not rewritten.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"

run() { echo "\$ $*"; eval "$@" 2>&1; echo "[exit code $?]"; echo; }
section() { echo; echo "################ $*"; }
wait_for_app() { for i in $(seq 1 90); do curl -sf --cacert certs/ca.crt https://localhost:8443/health >/dev/null && return 0; sleep 1; done; return 1; }

docker compose down >/dev/null 2>&1
[ -f certs/ca.crt ] || bash make-certs.sh > /dev/null

section "1. Run nginx and the application; only nginx opens ports to the machine"
docker compose build -q > /dev/null 2>&1
docker compose up -d > /dev/null 2>&1
wait_for_app
run "docker compose ps --format 'table {{.Service}}\t{{.Status}}\t{{.Ports}}'"
run "curl -sS --connect-timeout 3 http://localhost:8081/health"

section "2. HTTP is redirected to HTTPS"
run "curl -si http://localhost:8080/health"

section "3. HTTPS: before trusting the CA, then trusting the demo CA"
run "curl -sS https://localhost:8443/health 2>&1 | head -n 1"
run "curl -sS --cacert certs/ca.crt https://localhost:8443/health"
run "curl -sv --cacert certs/ca.crt https://localhost:8443/health 2>&1 | grep -iE 'SSL connection|subject:|issuer:|^< HTTP|^< strict-transport'"

section "4. What the application sees: when it ignores the X-Forwarded-* headers (none) and when it trusts them (framework)"
run "curl -s --cacert certs/ca.crt https://localhost:8443/caller"
FORWARD_HEADERS=framework docker compose up -d app > /dev/null 2>&1
wait_for_app
run "curl -s --cacert certs/ca.crt https://localhost:8443/caller"

section "5a. The application is fully stopped: what nginx answers"
docker compose stop app > /dev/null 2>&1
run "curl -si --cacert certs/ca.crt https://localhost:8443/health | head -n 1"
run "docker compose logs nginx 2>&1 | grep '\[error\]' | tail -n 1"
docker compose start app > /dev/null 2>&1
wait_for_app

section "5b. The application is restarting: the status code every half second until the application is ready"
docker compose restart app > /dev/null 2>&1 &
sleep 1
echo '$ docker compose restart app, then call https://localhost:8443/health every half second'
printf 'status codes: '
for i in $(seq 1 60); do
  code=$(curl -s -o /dev/null -w '%{http_code}' --cacert certs/ca.crt https://localhost:8443/health)
  printf '%s ' "$code"
  [ "$code" = 200 ] && break
  sleep 0.5
done
echo; echo
wait
run "docker compose logs nginx 2>&1 | grep 'Connection refused' | tail -n 1"

section "6. The application answers too slowly (nginx waits at most 2 seconds)"
run "curl -si --cacert certs/ca.crt -w '\n(took %{time_total} seconds)\n' 'https://localhost:8443/slow?seconds=5' | grep -E '^HTTP|took '"
run "curl -s --cacert certs/ca.crt 'https://localhost:8443/slow?seconds=1'"
run "docker compose logs nginx 2>&1 | grep 'timed out' | tail -n 1"

section "7. Clean up"
docker compose down > /dev/null 2>&1
