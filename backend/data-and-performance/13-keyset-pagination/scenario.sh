#!/bin/sh
# Run after `docker compose up -d` has finished loading the data (about 1 minute). Needs docker.
PSQL="docker exec -i moc-keyset-db psql -U moc -d moc -P pager=off"
Q() { $PSQL -qAt -c "$1"; }
PLAN() {   # run the plan twice (first run warms the cache), print the second
  $PSQL -qAt -c "EXPLAIN (ANALYZE, BUFFERS) $1" > /dev/null
  $PSQL -qAt -c "EXPLAIN (ANALYZE, BUFFERS) $1" | grep -E "Scan|Sort Method|Buffers: shared|Heap Fetches|Execution Time" | sed 's/^ *//' | awk '/^Buffers/ { if (seen) next; seen = 1 } { print }'
}
Q "DROP INDEX IF EXISTS idx_orders_created_id, idx_orders_covering"

echo "=== 1. OFFSET without an index on created_at: every page sorts all 1,000,000 rows ==="
for off in 0 100000 900000; do
  echo "--- OFFSET $off"
  PLAN "SELECT id, status, total, created_at FROM orders ORDER BY created_at DESC, id DESC LIMIT 20 OFFSET $off"
done

echo
echo "=== 2. Add the index that matches the ORDER BY, then OFFSET again ==="
Q "CREATE INDEX idx_orders_created_id ON orders (created_at DESC, id DESC)"
Q "ANALYZE orders"
for off in 0 1000 10000 100000 500000 900000; do
  echo "--- OFFSET $off"
  PLAN "SELECT id, status, total, created_at FROM orders ORDER BY created_at DESC, id DESC LIMIT 20 OFFSET $off"
done

echo
echo "=== 3. Keyset: remember the last row of the previous page (created_at, id) ==="
for off in 0 1000 10000 100000 500000 900000; do
  if [ "$off" = 0 ]; then
    echo "--- first page (no cursor)"
    PLAN "SELECT id, status, total, created_at FROM orders ORDER BY created_at DESC, id DESC LIMIT 20"
  else
    cur=$(Q "SELECT created_at || '|' || id FROM orders ORDER BY created_at DESC, id DESC LIMIT 1 OFFSET $((off - 1))")
    c=${cur%%|*}; i=${cur##*|}
    echo "--- page after row $off: cursor = ($c, $i)"
    PLAN "SELECT id, status, total, created_at FROM orders WHERE (created_at, id) < ('$c', $i) ORDER BY created_at DESC, id DESC LIMIT 20"
  fi
done

echo
echo "=== 4. Ties: created_at alone is not a unique cursor ==="
Q "SELECT 'rows: ' || count(*) || ', distinct created_at: ' || count(DISTINCT created_at) FROM orders"
$PSQL -qAt <<'SQL'
DO $$
DECLARE
  c timestamp; i bigint; ids bigint[]; wrong bigint[] := '{}'; right_ bigint[] := '{}';
BEGIN
  -- Walk 500 pages of 21 rows (an odd size, so a page boundary can fall between two orders of the same minute),
  -- starting below 1 June 2026, where every minute holds two orders.
  -- Wrong cursor: only created_at, strict "<".
  c := TIMESTAMP '2026-06-01';
  FOR p IN 1..500 LOOP
    SELECT array_agg(id ORDER BY created_at DESC, id DESC), min(created_at) INTO ids, c
    FROM (SELECT id, created_at FROM orders WHERE created_at < c ORDER BY created_at DESC, id DESC LIMIT 21) t;
    wrong := wrong || ids;
  END LOOP;
  -- Right cursor: the pair (created_at, id), taken from the last row of the previous page.
  c := TIMESTAMP '2026-06-01'; i := NULL;
  FOR p IN 1..500 LOOP
    IF i IS NULL THEN
      SELECT array_agg(id ORDER BY created_at DESC, id DESC) INTO ids
      FROM (SELECT id, created_at FROM orders WHERE created_at < c ORDER BY created_at DESC, id DESC LIMIT 21) t;
    ELSE
      SELECT array_agg(id ORDER BY created_at DESC, id DESC) INTO ids
      FROM (SELECT id, created_at FROM orders WHERE (created_at, id) < (c, i) ORDER BY created_at DESC, id DESC LIMIT 21) t;
    END IF;
    right_ := right_ || ids;
    i := ids[21]; SELECT created_at INTO c FROM orders WHERE id = i;
  END LOOP;
  RAISE NOTICE 'the real first 10500 rows below 1 June 2026, missed by the walk with created_at only: % rows', (
    SELECT count(*) FROM (SELECT id FROM orders WHERE created_at < TIMESTAMP '2026-06-01' ORDER BY created_at DESC, id DESC LIMIT 10500) t WHERE id <> ALL (wrong));
  RAISE NOTICE 'the same, for the walk with (created_at, id): % rows', (
    SELECT count(*) FROM (SELECT id FROM orders WHERE created_at < TIMESTAMP '2026-06-01' ORDER BY created_at DESC, id DESC LIMIT 10500) t WHERE id <> ALL (right_));
END $$;
SQL

echo
echo "=== 5. Covering index: the query reads only id, status, total, created_at ==="
echo "--- index (created_at DESC, id DESC): the plan still visits the table for status and total"
PLAN "SELECT id, status, total, created_at FROM orders WHERE (created_at, id) < ('2026-06-01 12:00', 500000) ORDER BY created_at DESC, id DESC LIMIT 200"
Q "SELECT 'index (created_at DESC, id DESC): ' || pg_size_pretty(pg_relation_size('idx_orders_created_id'))"
Q "CREATE INDEX idx_orders_covering ON orders (created_at DESC, id DESC) INCLUDE (status, total)"
Q "DROP INDEX idx_orders_created_id"
Q "VACUUM ANALYZE orders"
echo "--- index (created_at DESC, id DESC) INCLUDE (status, total), after VACUUM"
PLAN "SELECT id, status, total, created_at FROM orders WHERE (created_at, id) < ('2026-06-01 12:00', 500000) ORDER BY created_at DESC, id DESC LIMIT 200"
echo "--- asking for one more column (customer_name) breaks the covering"
PLAN "SELECT id, customer_name, status, total, created_at FROM orders WHERE (created_at, id) < ('2026-06-01 12:00', 500000) ORDER BY created_at DESC, id DESC LIMIT 200"
echo "--- index size"
Q "SELECT 'table: ' || pg_size_pretty(pg_relation_size('orders')) || ', covering index: ' || pg_size_pretty(pg_relation_size('idx_orders_covering'))"
