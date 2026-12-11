#!/usr/bin/env bash
# Runs the API with rate limiting (5 requests per 10 seconds per key) and calls it with curl. Every command is printed after a $ and then comes the real output.
# Needs Docker. On Git Bash for Windows: MSYS_NO_PATHCONV=1 so the paths in docker commands are not rewritten.
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"

run_cmd() { echo "\$ $*"; eval "$@" 2>&1; echo "[exit code $?]"; echo; }
section() { echo; echo "################ $*"; }
# Compact print: the status code and the rate limit headers of one call
call() { curl -si "$@" http://localhost:8082/api/items | grep -iE '^HTTP/|^X-RateLimit|^Retry-After' | tr -d '\r' | tr '\n' ' '; echo; }

docker compose down >/dev/null 2>&1
docker compose --profile app up -d app >/dev/null 2>&1
for i in $(seq 1 120); do curl -sf http://localhost:8082/health >/dev/null && break; sleep 1; done
# Make one warm-up call with another key so the first Redis connection (slower than 300 ms) does not mix into the measurement, then clear Redis
curl -s -o /dev/null -H 'X-Api-Key: warm-up' http://localhost:8082/api/items
sleep 1
docker exec moc-ratelimit-redis redis-cli FLUSHALL >/dev/null

section "1. Seven calls in a row (limit of 5 requests per 10 seconds, the key is the caller's address)"
for i in 1 2 3 4 5 6 7; do echo -n "call $i: "; call; done

section "2. The content of the answer when blocked"
run_cmd "curl -si http://localhost:8082/api/items | sed -n '1p;/^Retry-After/p;/^{/p' | tr -d '\r'"

section "3. Another caller (another API key) is not affected"
echo -n 'key customer-b, call 1: '; call -H 'X-Api-Key: customer-b'
echo -n 'key customer-b, call 2: '; call -H 'X-Api-Key: customer-b'
echo -n 'default address, still blocked: '; call

section "4. Wait for the Retry-After time to pass, then call again"
sleep 11
echo -n 'after 11 seconds: '; call

section "5. Redis stops answering: the API keeps running (fail open), with a header saying the limit was skipped"
docker compose stop redis >/dev/null 2>&1
run_cmd "curl -si -w '\n(took %{time_total} seconds)\n' http://localhost:8082/api/items | grep -iE '^HTTP/|^X-RateLimit|took ' | tr -d '\r'"
docker compose start redis >/dev/null 2>&1

docker compose down >/dev/null 2>&1
