#!/usr/bin/env bash
# Use after copying version 3 into the page: bash try-revalidate-now.sh
# Edits the title, calls /api/revalidate, then shows the page changing right away (without waiting for the 10 seconds).
set -uo pipefail
cd "$(dirname "$0")"
cp data/posts.json /tmp/posts-original.json
npx next build > /tmp/build.log 2>&1
(REVALIDATE_SECRET=test-secret npx next start -p 3100 > /tmp/server.log 2>&1 &)
sleep 4
ask() { curl -s -D /tmp/h.txt localhost:3100/posts/xin-chao -o /tmp/b.html
  echo "  $(grep -io '^x-nextjs-cache: .*' /tmp/h.txt | tr -d '\r' || true) | $(grep -o '<h1>[^<]*' /tmp/b.html | sed 's/<h1>//')"; }
echo "Before the edit:"; ask
sed -i 's/"title": "Xin chào"/"title": "Xin chào, bản sửa"/' data/posts.json
echo "File edited. Look right away (refresh not called yet):"; ask
echo "Calling /api/revalidate without the secret:"
curl -s -o /dev/null -w "  HTTP %{http_code}\n" -X POST localhost:3100/api/revalidate -d '{"slug":"xin-chao"}'
echo "Calling /api/revalidate with the secret:"
curl -s -X POST localhost:3100/api/revalidate -H "x-revalidate-secret: test-secret" -d '{"slug":"xin-chao"}'; echo
echo "Looking again:"; ask; ask
echo "Server log:"; grep "\[db\]" /tmp/server.log
cp /tmp/posts-original.json data/posts.json
PID=$(netstat -ano 2>/dev/null | grep ":3100 .*LISTENING" | awk '{print $5}' | head -1)
[ -n "${PID:-}" ] && taskkill //F //PID "$PID" > /dev/null 2>&1 || kill $(lsof -ti:3100) 2>/dev/null || true
