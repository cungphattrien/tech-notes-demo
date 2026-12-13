#!/usr/bin/env bash
# Real lab: two order-api containers ("tasks") behind HAProxy (ALB stand-in).
# Shows: startup time (why the grace period exists), round-robin, the failover window
# when one task dies, and the time it takes to rejoin. Run: bash try-it.sh
set -u
cd "$(dirname "$0")"
URL=http://localhost:8090

now_ms() { date +%s%3N; }
host_of() { curl -s -m 1 "$URL/info" | sed -n 's/.*"host":"\([^"]*\)".*/\1/p'; echo; }

echo "=== 1. Start two tasks and the proxy ==="
T0=$(now_ms)
docker compose --profile lab up -d --build task-a task-b proxy >/dev/null 2>&1
for t in task-a task-b; do
  until docker logs moc-$t 2>&1 | grep -q "Started .* in"; do sleep 0.5; done
  docker logs moc-$t 2>&1 | grep -o "Started .* in [0-9.]* seconds" | sed "s/^/$t: /"
done

echo
echo "=== 2. Wait until the proxy marks both targets healthy (rise 2 x inter 2s) ==="
until [ "$(curl -s -o /dev/null -w '%{http_code}' -m 1 $URL/health)" = "200" ]; do sleep 0.2; done
sleep 5
echo "10 requests to /info, which task answered:"
for i in $(seq 1 10); do host_of; done | sed "/^$/d" | sort | uniq -c

echo
echo "=== 3. Kill task-b while sending 10 requests per second ==="
LOG=$(mktemp)
( for i in $(seq 1 300); do
    code=$(curl -s -o /dev/null -w '%{http_code}' -m 1 $URL/health)
    echo "$(now_ms) $code"
    sleep 0.1
  done ) > "$LOG" &
LOADPID=$!
sleep 3
KILL=$(now_ms)
docker kill moc-task-b >/dev/null
echo "task-b killed"
wait $LOADPID
awk -v k=$KILL '$1>=k { n++; if ($2!=200) { bad++; if (!first) first=$1; last=$1 } }
  END { printf "requests after the kill: %d, failed: %d\n", n, bad;
        if (bad) printf "failed requests lasted from +%d ms to +%d ms after the kill\n", first-k, last-k }' "$LOG"
echo "status codes after the kill:"
awk -v k=$KILL '$1>=k {print $2}' "$LOG" | sort | uniq -c

echo
echo "=== 4. Bring task-b back and time how long until it takes traffic again ==="
S=$(now_ms)
docker start moc-task-b >/dev/null
until [ "$(for i in $(seq 1 6); do host_of; done | sed "/^$/d" | sort -u | wc -l)" -ge 2 ]; do sleep 0.5; done
E=$(now_ms)
echo "task-b receives traffic again after $(( (E - S) / 1000 )) s (container start + Spring Boot startup + rise x inter)"

rm -f "$LOG"
echo
echo "Clean up: docker compose --profile lab down -v"
