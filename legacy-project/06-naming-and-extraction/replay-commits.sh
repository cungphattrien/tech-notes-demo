#!/usr/bin/env bash
# Build a practice Git repository, then recreate the four commits that clean up server.ts in the order of the post.
# Usage: bash replay-commits.sh <target-folder>
set -euo pipefail
TARGET="${1:?Need a target folder, for example: bash replay-commits.sh ~/moc-orders-06}"
ROOT="$(cd "$(dirname "$0")" && pwd)"
me() { git -c user.name="You" -c user.email="you@moc.example" "$@"; }

mkdir -p "$TARGET/src" && cd "$TARGET"
git init -q -b main
cp -r "$ROOT/data" "$ROOT/package.json" "$ROOT/package-lock.json" .
cp "$ROOT/before/server.ts" "$ROOT/before/orders.ts" "$ROOT/src/orders.test.ts" src/
printf 'node_modules/\n' > .gitignore
me add . && me commit -q -m "State after merging the price fix (previous post)"
git switch -q -c refactor/don-server-ts

cp "$ROOT/src/server.test.ts" src/
me add src/server.test.ts && me commit -q -m "test: capture the behavior of server.ts before cleaning it up"

# Rename step: only rename, do not move any code yet.
sed -e 's/const dataFile/const ORDERS_FILE/; s/readFileSync(dataFile/readFileSync(ORDERS_FILE/' \
    -e 's/rawOrders/ordersInFile/g; s/const body/const orderListJson/; s/end(body)/end(orderListJson)/' \
    -e 's/(req, res)/(request, response)/; s/req\.url/request.url/; s/res\.writeHead/response.writeHead/g' \
    "$ROOT/before/server.ts" > src/server.ts
cp "$ROOT/src/orders.ts" src/orders.ts
me add src && me commit -q -m "refactor: name variables after what they hold"

cp "$ROOT/src/server.ts" "$ROOT/src/order-file.ts" "$ROOT/src/order-server.ts" src/
me add src && me commit -q -m "refactor: split file reading and server creation out of server.ts"

cp "$ROOT/src/order-file.test.ts" "$ROOT/src/order-server.test.ts" src/
me add src && me commit -q -m "test: add tests for loadOrders and createOrderServer"
echo "Practice repository created at $TARGET, on branch $(git branch --show-current)"
