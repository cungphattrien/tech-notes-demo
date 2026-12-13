#!/usr/bin/env bash
# Re-run the Git steps of the post in a temporary folder: two branches, fast-forward, conflict, push, clone, pull.
# "GitHub" here is a local bare repo, so it runs without an account or a network.
# Needs: git (2.28 or newer, for init -b), mvn, JDK 25. Run: bash run-demo.sh
set -u
SRC="$(cd "$(dirname "$0")" && pwd)"
BASE="$SRC/../07-git-basics"          # project ở đầu bài: bản cuối của tập 7
TMP="$(mktemp -d)"
echo "Temporary folder: $TMP"
mkdir "$TMP/order-app"; cd "$TMP/order-app"
cp -r "$BASE/pom.xml" "$BASE/src" "$BASE/.gitignore" .
# Normalise line endings to LF so the patch files apply on every machine.
find . -type f \( -name "*.java" -o -name "*.xml" -o -name ".gitignore" \) -exec sed -i.bak 's/\r$//' {} \; -exec rm -f {}.bak \;

step() { echo; echo "\$ $*"; "$@"; }
run_tests() {
  if ! command -v mvn > /dev/null; then echo "(mvn not found, skipping the test step)"; return; fi
  mvn -q test > /dev/null 2>&1 && echo "(mvn test: passed)" || echo "(mvn test: FAILED)"
}

git init -q -b main
git config user.name "Minh"; git config user.email "minh@example.com"
git add .; git commit -q -m "Order calculation and tests for OrderCalculator"

step git switch -c buy-2-get-1-promotion
git apply "$SRC/patches/01-khuyen-mai-mua-2-tang-1.patch"; run_tests
git add .; step git commit -m "Try the buy 2 get 1 promotion"

step git switch main
step git switch -c block-negative-total
git apply "$SRC/patches/02-chan-tong-tien-am.patch"; run_tests
git add .; step git commit -m "Throw an error when the total is negative"

step git switch main
step git merge block-negative-total
step git log --oneline --graph --all
step git merge buy-2-get-1-promotion
step git status
echo; echo "--- The end of OrderCalculatorTest.java now has conflict markers:"; tail -10 src/test/java/vn/moc/orders/OrderCalculatorTest.java

# Resolve the conflict: keep both tests (the resolved version is the file in this episode's folder).
cp "$SRC/src/test/java/vn/moc/orders/OrderCalculatorTest.java" src/test/java/vn/moc/orders/OrderCalculatorTest.java
sed -i.bak 's/\r$//' src/test/java/vn/moc/orders/OrderCalculatorTest.java; rm -f src/test/java/vn/moc/orders/OrderCalculatorTest.java.bak
run_tests
step git add src/test/java/vn/moc/orders/OrderCalculatorTest.java
step git commit --no-edit
step git log --oneline --graph
step git branch -d buy-2-get-1-promotion block-negative-total

# A fake "GitHub": a bare repo whose default branch is main, like GitHub.
git init -q --bare -b main "$TMP/remote/order-app.git"
step git remote add origin "$TMP/remote/order-app.git"
step git push
step git push -u origin main
cd "$TMP"
step git clone "$TMP/remote/order-app.git" second-machine
