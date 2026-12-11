-- Composite index (customer_name, created_at): the column order decides which queries can use it.
DROP INDEX IF EXISTS idx_orders_day;
DROP INDEX IF EXISTS idx_orders_status;
\echo '--- A. customer + June, only the single-column index on customer_name'
\o /dev/null
SELECT count(*) FROM orders WHERE customer_name = 'Customer 123' AND created_at >= DATE '2026-06-01' AND created_at < DATE '2026-07-01';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE customer_name = 'Customer 123' AND created_at >= DATE '2026-06-01' AND created_at < DATE '2026-07-01';
DROP INDEX idx_orders_customer;
CREATE INDEX idx_orders_customer_day ON orders (customer_name, created_at);
ANALYZE orders;
\echo '--- B. same query as A, with the composite index (customer_name, created_at)'
\o /dev/null
SELECT count(*) FROM orders WHERE customer_name = 'Customer 123' AND created_at >= DATE '2026-06-01' AND created_at < DATE '2026-07-01';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE customer_name = 'Customer 123' AND created_at >= DATE '2026-06-01' AND created_at < DATE '2026-07-01';
\echo '--- C. filter by day only, still only the composite index (its first column is customer_name)'
\o /dev/null
SELECT count(*) FROM orders WHERE created_at >= DATE '2026-06-15' AND created_at < DATE '2026-06-16';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE created_at >= DATE '2026-06-15' AND created_at < DATE '2026-06-16';
