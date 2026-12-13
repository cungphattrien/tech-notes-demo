#!/usr/bin/env bash
# Usage: bash measure-speed.sh 2   (or 3). Builds that version, then measures the response time of 10 consecutive requests.
set -uo pipefail
cd "$(dirname "$0")"
cp versions/$1-*.js "app/posts/[slug]/page.js"
npx next build > /tmp/build.log 2>&1
(npx next start -p 3100 > /tmp/server.log 2>&1 &)
sleep 4
curl -s localhost:3100/posts/xin-chao -o /dev/null   # warm-up request, not counted
for i in 1 2 3 4 5 6 7 8 9 10; do curl -s -o /dev/null -w "%{time_total}\n" localhost:3100/posts/xin-chao; done | sort -n | awk '{a[NR]=$1} END {printf "  fastest %.0f ms, slowest %.0f ms, median %.0f ms\n", a[1]*1000, a[NR]*1000, a[int((NR+1)/2)]*1000}'
echo "  database queries: $(grep -c '\[db\]' /tmp/server.log) (11 requests)"
PID=$(netstat -ano 2>/dev/null | grep ":3100 .*LISTENING" | awk '{print $5}' | head -1)
[ -n "${PID:-}" ] && taskkill //F //PID "$PID" > /dev/null 2>&1 || kill $(lsof -ti:3100) 2>/dev/null || true
