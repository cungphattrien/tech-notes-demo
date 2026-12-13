#!/usr/bin/env bash
# Try the OrderServer API with curl. Run after the server has started (port 8080).
# Usage: bash try-api.sh
# The request body is in a UTF-8 file (-d @file) so Vietnamese text does not get garbled on Windows.
B=http://localhost:8080
H='Content-Type: application/json'

run() { printf '\n$ %s\n' "$1"; eval "$1"; printf '\n'; }

run "curl -si $B/orders"
run "curl -si $B/orders/1"
run "curl -si $B/orders/99"
run "curl -si -X POST $B/orders -H '$H' -d @new-order.json"
run "curl -s $B/orders"
run "curl -si -X POST $B/orders -H '$H' -d @incomplete-order.json"
run "curl -si -X DELETE $B/orders/1"
run "curl -si -X PUT $B/orders/2 -H '$H' -d @edit-order.json"
run "curl -si $B/orders/abc"
run "curl -si '$B/getOrder?id=99'"
