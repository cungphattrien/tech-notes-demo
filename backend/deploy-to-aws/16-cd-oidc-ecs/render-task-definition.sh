#!/usr/bin/env bash
# What aws-actions/amazon-ecs-render-task-definition does, done with jq: put a new image URI into the container "order-api" of
# task-definition.json and write a new file. Then show what changed. Needs docker. Run: bash render-task-definition.sh
set -u
cd "$(dirname "$0")"
NEW_IMAGE="123456789012.dkr.ecr.ap-southeast-1.amazonaws.com/order-api:sha-def5678"
export MSYS_NO_PATHCONV=1
docker run --rm -v "$PWD":/w -w /w ghcr.io/jqlang/jq:latest \
  --arg image "$NEW_IMAGE" '(.containerDefinitions[] | select(.name == "order-api") | .image) = $image' task-definition.json > rendered-task-definition.json
echo "image before: $(docker run --rm -v "$PWD":/w -w /w ghcr.io/jqlang/jq:latest -r '.containerDefinitions[0].image' task-definition.json)"
echo "image after : $(docker run --rm -v "$PWD":/w -w /w ghcr.io/jqlang/jq:latest -r '.containerDefinitions[0].image' rendered-task-definition.json)"
echo
echo "diff of the two files (both re-printed by jq so only real changes show):"
JQ() { docker run --rm -i -v "$PWD":/w -w /w ghcr.io/jqlang/jq:latest "$@"; }
JQ . task-definition.json > before.tmp.json
JQ . rendered-task-definition.json > after.tmp.json
diff before.tmp.json after.tmp.json && echo "(no difference)"
rm -f rendered-task-definition.json before.tmp.json after.tmp.json
