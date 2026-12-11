-- There is an index on created_at, but how must the condition be written for PostgreSQL to use it?
CREATE INDEX idx_orders_day ON orders (created_at);
ANALYZE orders;
\echo '--- Way 1: wrap the column in a function (created_at::date)'
\o /dev/null
SELECT count(*) FROM orders WHERE created_at::date = DATE '2026-06-15';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE created_at::date = DATE '2026-06-15';
\echo '--- Way 2: compare the bare column with a range'
\o /dev/null
SELECT count(*) FROM orders WHERE created_at >= DATE '2026-06-15' AND created_at < DATE '2026-06-16';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE created_at >= DATE '2026-06-15' AND created_at < DATE '2026-06-16';
