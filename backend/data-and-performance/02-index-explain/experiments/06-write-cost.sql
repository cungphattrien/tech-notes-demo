-- Indexes slow down writes: insert 500,000 rows into a test table without indexes and with 3 indexes.
\timing on
CREATE TABLE orders_test (customer_name TEXT NOT NULL, status TEXT NOT NULL, created_at TIMESTAMP NOT NULL);
\echo '--- No index'
INSERT INTO orders_test SELECT customer_name, status, created_at FROM orders LIMIT 500000;
TRUNCATE orders_test;
INSERT INTO orders_test SELECT customer_name, status, created_at FROM orders LIMIT 500000;
TRUNCATE orders_test;
CREATE INDEX ON orders_test (customer_name);
CREATE INDEX ON orders_test (created_at);
CREATE INDEX ON orders_test (customer_name, created_at);
\echo '--- Three indexes'
INSERT INTO orders_test SELECT customer_name, status, created_at FROM orders LIMIT 500000;
TRUNCATE orders_test;
INSERT INTO orders_test SELECT customer_name, status, created_at FROM orders LIMIT 500000;
\timing off
SELECT pg_size_pretty(pg_table_size('orders_test')) AS table_size, pg_size_pretty(pg_indexes_size('orders_test')) AS three_indexes;
DROP TABLE orders_test;
