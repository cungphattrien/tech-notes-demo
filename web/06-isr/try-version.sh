#!/usr/bin/env bash
# Usage: bash try-version.sh 2   (or 3). Copies the version into the page, builds, starts the server on port 3100,
# sends 5 requests, edits the post title in data/posts.json, waits 11 seconds, sends 3 more requests, waits 2 seconds, sends 2 more, then prints the [db] log.
set -uo pipefail
cd "$(dirname "$0")"
FILE=$(ls versions/$1-*.js)
cp "$FILE" "app/posts/[slug]/page.js"
cp data/posts.json /tmp/posts-original.json
npx next build > /tmp/build.log 2>&1
(npx next start -p 3100 > /tmp/server.log 2>&1 &)
sleep 4
ask() { curl -s -D /tmp/h.txt localhost:3100/posts/xin-chao -o /tmp/b.html
  echo "  $(grep -io '^x-nextjs-cache: .*' /tmp/h.txt | tr -d '\r' || true) | $(grep -o '<h1>[^<]*' /tmp/b.html | sed 's/<h1>//')"; }
echo "First 5 requests:"; for i in 1 2 3 4 5; do ask; done
sed -i 's/"title": "Xin chào"/"title": "Xin chào, bản sửa"/' data/posts.json
echo "Edited the title in data/posts.json. Waiting 11 seconds..."; sleep 11
echo "Next 3 requests:"; for i in 1 2 3; do ask; done
sleep 2; echo "Two seconds later:"; for i in 1 2; do ask; done
echo "Server log:"; grep "\[db\]" /tmp/server.log
cp /tmp/posts-original.json data/posts.json
# Stop the server (Windows: find the process listening on port 3100; macOS/Linux: use `kill $(lsof -ti:3100)`).
PID=$(netstat -ano 2>/dev/null | grep ":3100 .*LISTENING" | awk '{print $5}' | head -1)
[ -n "${PID:-}" ] && taskkill //F //PID "$PID" > /dev/null 2>&1 || kill $(lsof -ti:3100) 2>/dev/null || true
