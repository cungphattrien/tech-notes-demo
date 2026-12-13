#!/usr/bin/env bash
# Build a Git repository to practice this post: the main branch has the code of episode 1 (the page crash is fixed),
# and the working folder holds the price fix + tests of episodes 2–3, NOT committed, plus a few things left behind.
# Usage: bash create-practice-repo.sh <target-folder>
set -euo pipefail
TARGET="${1:?Need a target folder, for example: bash create-practice-repo.sh ~/moc-orders}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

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

# The changes of episodes 2–3, not committed.
cp "$ROOT/03-test-vitest/src/"*.ts src/
cp "$ROOT/03-test-vitest/package.json" "$ROOT/03-test-vitest/package-lock.json" .
cp -r "$ROOT/03-test-vitest/wrong-test" .
mkdir -p .vscode && cp "$ROOT/02-debug-breakpoint/.vscode/launch.json" .vscode/
# A log line forgotten since debugging.
sed -i 's|^const orders = rawOrders.map(normalizeOrder);|const orders = rawOrders.map(normalizeOrder);\nconsole.log("DEBUG order 1044:", orders[3]);|' src/server.ts
echo "Practice repository created at $TARGET (fake remote: $TARGET.git)"
