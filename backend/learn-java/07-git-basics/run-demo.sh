#!/usr/bin/env bash
# Re-run the Git steps of the post in a temporary folder, without touching any other repo.
# Needs: git, mvn, JDK 25. Run: bash run-demo.sh
set -u
SRC="$(cd "$(dirname "$0")" && pwd)"
TMP="$(mktemp -d)"
echo "Temporary folder: $TMP"
mkdir "$TMP/order-app"
cp -r "$SRC/pom.xml" "$SRC/src" "$SRC/.gitignore" "$TMP/order-app/"
cd "$TMP/order-app"

step() { echo; echo "\$ $*"; "$@"; }
run_tests() {
  if ! command -v mvn > /dev/null; then echo "(mvn not found, skipping the test step)"; return; fi
  mvn -q test > /dev/null 2>&1 && echo "mvn test: passed" || echo "mvn test: FAILED"
}

step git init -b main
step git status
step git add .
step git status
# The identity is set only for this temporary repo (no --global), so your machine settings stay untouched.
git config user.name "Minh"
git config user.email "minh@example.com"
step git commit -m "Order calculation and tests for OrderCalculator"
step git log

# Bring back the bug (> instead of >=) and see where Git points at the change.
sed -i.bak 's/totalAmount >= DISCOUNT_THRESHOLD/totalAmount > DISCOUNT_THRESHOLD/' src/main/java/vn/moc/orders/OrderCalculator.java
rm -f src/main/java/vn/moc/orders/OrderCalculator.java.bak
run_tests
step git status
step git diff
step git restore src/main/java/vn/moc/orders/OrderCalculator.java
run_tests

# A real change: the sample bill gets one more peach tea.
sed -i.bak 's/{"Cà phê sữa", "Bánh mì que"}/{"Cà phê sữa", "Bánh mì que", "Trà đào"}/; s/{2, 2}/{2, 2, 1}/; s/{35_000, 15_000}/{35_000, 15_000, 45_000}/' src/main/java/vn/moc/orders/App.java
rm -f src/main/java/vn/moc/orders/App.java.bak
step git add src/main/java/vn/moc/orders/App.java
step git diff --staged
step git commit -m "Sample bill adds one peach tea"
step git revert --no-edit HEAD
step git log --oneline
