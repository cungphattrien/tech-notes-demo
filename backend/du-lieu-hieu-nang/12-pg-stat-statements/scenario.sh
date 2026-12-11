#!/bin/sh
# Run after `docker compose up -d` has finished loading the data (about 1 minute). Needs docker.
PSQL="docker exec -i moc-pgss-db psql -U moc -d moc -P pager=off"
docker cp load moc-pgss-db:/tmp/load > /dev/null

run_load() {   # 20-second load: 4 connections, a weighted mix of four query types
  docker exec moc-pgss-db pgbench -n -U moc -d moc -c 4 -T 20 \
    -f /tmp/load/order-by-id.sql@60 -f /tmp/load/orders-by-customer.sql@10 \
    -f /tmp/load/latest-orders.sql@5 -f /tmp/load/count-by-status.sql@1 2>&1 | grep -E "number of transactions actually processed|latency average = .* ms$|tps = |SQL script|transactions \\(" | sed "s#/tmp/load/##"
}
top_queries() {
  $PSQL -c "SELECT left(regexp_replace(query, '\s+', ' ', 'g'), 62) AS query,
                   calls,
                   round(mean_exec_time::numeric, 2) AS avg_ms,
                   round((total_exec_time / 1000)::numeric, 1) AS total_sec,
                   round((100 * total_exec_time / sum(total_exec_time) OVER ())::numeric, 1) AS percent
            FROM pg_stat_statements
            WHERE query NOT ILIKE '%pg_stat_statements%' AND query ILIKE '%FROM orders%'
            ORDER BY total_exec_time DESC LIMIT 4"
}

$PSQL -qc "DROP INDEX IF EXISTS idx_orders_customer_latest, idx_orders_created_at" > /dev/null
echo "=== 1. First load run (no index except the primary key) ==="
$PSQL -qc "SELECT pg_stat_statements_reset()" > /dev/null
run_load
echo
echo "=== 2. Which queries cost the most time (ranked by total time) ==="
top_queries
echo
echo "=== 3. Plan of the top query ==="
$PSQL -c "EXPLAIN (ANALYZE, BUFFERS) SELECT id, status, total FROM orders WHERE customer_name = 'Customer 42' ORDER BY created_at DESC LIMIT 20" | grep -E "Scan|Sort|Buffers: shared|Execution Time|Rows Removed"
echo
echo "=== 4. Add indexes for the top two queries, measure again ==="
$PSQL -qc "CREATE INDEX idx_orders_customer_latest ON orders (customer_name, created_at DESC)" > /dev/null
$PSQL -qc "CREATE INDEX idx_orders_created_at ON orders (created_at)" > /dev/null
$PSQL -qc "ANALYZE orders" > /dev/null
$PSQL -qc "SELECT pg_stat_statements_reset()" > /dev/null
run_load
echo
top_queries
echo
$PSQL -c "EXPLAIN (ANALYZE, BUFFERS) SELECT id, status, total FROM orders WHERE customer_name = 'Customer 42' ORDER BY created_at DESC LIMIT 20" | grep -E "Scan|Sort|Buffers: shared|Execution Time"
