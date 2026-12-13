#!/bin/bash
# Compare page-number pagination with cursor pagination when a new order is inserted between two calls.
# Needs order-api running on port 8081 (see the README). Each run creates 2 more new orders.
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"cashier","password":"moc-dev-123"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
H="Authorization: Bearer $TOKEN"
ids() { grep -o '"id":[0-9]*' | cut -d: -f2 | tr '\n' ' '; echo; }
placeOrder() { echo -n "(placed one more order: HTTP "; curl -s -X POST localhost:8081/orders -H "$H" -H "Content-Type: application/json" -d @place-order.json -o /dev/null -w "%{http_code}"; echo ")"; }

echo "== By page number (page, size=5)"
echo -n "page 0: "; curl -s "localhost:8081/orders/summary?page=0&size=5" -H "$H" | ids
placeOrder
echo -n "page 1: "; curl -s "localhost:8081/orders/summary?page=1&size=5" -H "$H" | ids

echo "== By cursor (size=5)"
PAGE=$(curl -s "localhost:8081/orders/page?size=5" -H "$H")
echo -n "first page:  "; echo "$PAGE" | ids
CURSOR=$(echo "$PAGE" | sed 's/.*"next":"\([^"]*\)".*/\1/')
placeOrder
echo -n "next page: "; curl -s "localhost:8081/orders/page?size=5&after=$CURSOR" -H "$H" | ids
