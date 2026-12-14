#!/usr/bin/env bash
# Runs the three experiments. Needs docker. The first run takes a few minutes because Maven downloads the libraries.
# To run one experiment only: EXPERIMENTS=2 bash run.sh
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1   # Git Bash on Windows
docker compose up -d kafka > /dev/null 2>&1
docker compose run --rm -e EXPERIMENTS="${EXPERIMENTS:-1,2,3}" scenario 2>&1 | grep -v "^ Container\|^ Volume\|^ Network"
docker compose down -v > /dev/null 2>&1
