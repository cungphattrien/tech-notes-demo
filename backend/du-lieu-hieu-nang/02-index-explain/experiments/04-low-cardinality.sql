-- An index on a column with only two values (status): how much does it help?
CREATE INDEX idx_orders_status ON orders (status);
ANALYZE orders;
SELECT status, count(*) AS order_count, round(100.0 * count(*) / sum(count(*)) OVER (), 1) AS percent FROM orders GROUP BY status ORDER BY status;
\echo '--- status = DONE (about 92 percent of the rows)'
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE status = 'DONE';
\echo '--- status = CANCELLED (about 8 percent of the rows)'
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE status = 'CANCELLED';
