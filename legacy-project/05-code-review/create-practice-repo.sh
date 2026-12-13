#!/usr/bin/env bash
# Build the Git repository in exactly the state at the end of the previous post: branch fix/legacy-pos-order-price has two commits,
# pushed to the fake "remote" and waiting for review.
# Usage: bash create-practice-repo.sh <target-folder>
set -euo pipefail
TARGET="${1:?Need a target folder, for example: bash create-practice-repo.sh ~/moc-orders}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
me() { git -c user.name="You" -c user.email="you@moc.example" "$@"; }

mkdir -p "$TARGET" "$TARGET.git"
git init -q --bare -b main "$TARGET.git"          # a fake "remote" repository that stands in for GitHub
cd "$TARGET"
git init -q -b main
git remote add origin "$TARGET.git"

# Two commits that already exist on main.
cp -r "$ROOT/01-read-stack-trace/data" "$ROOT/01-read-stack-trace/src" .
printf 'node_modules/\n' > .gitignore
git add . && git -c user.name="Tuan" -c user.email="tuan@moc.example" commit -q -m "Order system: order list and totals"
git commit -q --allow-empty -m "fix: the orders page does not crash when a counter order has no customer"
git push -q -u origin main

# The two commits of the pull request from the previous post.
git switch -q -c fix/legacy-pos-order-price
cp "$ROOT/03-test-vitest/src/orders.ts" "$ROOT/03-test-vitest/src/server.ts" src/
git add src/orders.ts src/server.ts
me commit -q -m 'fix: read prices like "35.000" from the old point-of-sale correctly'
cp "$ROOT/03-test-vitest/src/orders.test.ts" src/
cp "$ROOT/03-test-vitest/package.json" "$ROOT/03-test-vitest/package-lock.json" .
git add package.json package-lock.json src/orders.test.ts
me commit -q -m "test: add Vitest and a test that locks the order 1044 bug"
git push -q -u origin fix/legacy-pos-order-price
echo "Practice repository created at $TARGET, on branch $(git branch --show-current)"
