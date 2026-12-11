#!/usr/bin/env bash
# Runs on your machine (needs Docker) what the workflow will do on GitHub: check the workflow syntax with actionlint,
# run `mvn -B verify` like the job "test", then build the image like the job "image" (without pushing it to a registry). Every command is printed with a $ and then comes the real output.
# NOT possible here: the workflow itself on GitHub (needs a repo on GitHub) and pushing the image to GHCR.
export MSYS_NO_PATHCONV=1
set -o pipefail   # the exit code of the whole pipeline, so a red test step reports a non-zero code
cd "$(dirname "$0")"
HERE="$(pwd -W 2>/dev/null || pwd)"
CALCULATOR=src/main/java/com/moc/orderapi/TotalCalculator.java

run() { echo "\$ $*"; eval "$@" 2>&1; echo "[exit code $?]"; echo; }
section() { echo; echo "################ $*"; }
cp $CALCULATOR /tmp/TotalCalculator.java.original

ACTIONLINT="docker run --rm -v \"$HERE\":/repo -w /repo rhysd/actionlint:1.7.12 -no-color"
MVN="docker run --rm -v \"$HERE\":/app -v moc-m2-demo:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn -B verify"

section "1. Check the workflow syntax with actionlint: the correct file"
run "$ACTIONLINT .github/workflows/ci.yml"

section "2. actionlint with the workflow that is wrong on purpose"
run "$ACTIONLINT bad-example/ci-wrong.yml"

section "3. The job test: mvn -B verify (only the summary lines are printed)"
run "$MVN 2>&1 | grep -E 'Tests run:|BUILD|Total time'"

section "4. The job test when a test is red (change >= to > in TotalCalculator.java)"
sed -i 's/subtotal >= DISCOUNT_THRESHOLD/subtotal > DISCOUNT_THRESHOLD/' $CALCULATOR
run "$MVN 2>&1 | grep -E 'Tests run:|FAIL|expected|BUILD'"
cp /tmp/TotalCalculator.java.original $CALCULATOR

section "5. The job image: build the image (not pushed), tag it by commit like the type=sha of metadata-action"
SHA=$(git rev-parse --short=7 HEAD)
run "docker build -q -t order-api:sha-$SHA ."
run "docker images order-api:sha-$SHA"
