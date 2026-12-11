#!/usr/bin/env bash
# Types Redis commands with redis-cli in the moc-redis container. Run it from the 06-redis-basics folder after `docker compose up -d redis`.
# --raw makes redis-cli print text as is instead of escape codes. Every command is printed after a ">" and then comes the answer.
rc() {
  local shown=""
  for a in "$@"; do case "$a" in *\ *) shown+=" \"$a\"" ;; *) shown+=" $a" ;; esac; done
  echo ">$shown"
  docker exec moc-redis redis-cli --raw "$@"
}
section() { echo; echo "--- $*"; }

docker exec moc-redis redis-cli FLUSHALL > /dev/null   # start from an empty Redis

section "Connection and version"
rc PING
echo "> INFO server (the redis_version line)"
docker exec moc-redis sh -c "redis-cli INFO server | grep redis_version"

section "String: simple values and counters"
rc SET item:1:name "Milk coffee"
rc GET item:1:name
rc SET flan:stock 10
rc DECR flan:stock
rc DECRBY flan:stock 3
rc GET flan:stock

section "Time to live (TTL): a key disappears by itself"
rc SET cart:lan "2 cups of milk coffee" EX 3
rc TTL cart:lan
sleep 4
rc GET cart:lan
rc TTL cart:lan

section "Hash: one object with several fields"
rc HSET order:1 customer Lan item "Milk coffee" quantity 2
rc HGETALL order:1
rc HINCRBY order:1 quantity 1
rc HGET order:1 quantity

section "List: a first-in first-out queue"
rc RPUSH queue:email "send email for order 1" "send email for order 2"
rc LPOP queue:email
rc LLEN queue:email

section "Set: a collection without duplicates"
rc SADD customers:bought-flan Lan Minh Lan
rc SCARD customers:bought-flan
rc SISMEMBER customers:bought-flan Lan
rc SISMEMBER customers:bought-flan Hoa

section "Sorted set: ranking by score"
rc ZADD top-items 4108 "Flan" 3900 "Milk coffee" 4108 "Bread stick" 2750 "Peach tea"
rc ZREVRANGE top-items 0 2 WITHSCORES

section "Listing keys: use SCAN, not KEYS, on a real server"
rc SCAN 0 MATCH "order:*"
