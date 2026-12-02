-- Chỉ mục làm chậm việc ghi: chèn 500.000 dòng vào bảng thử khi chưa có và khi có 3 chỉ mục.
\timing on
CREATE TABLE orders_thu (customer_name TEXT NOT NULL, status TEXT NOT NULL, created_at TIMESTAMP NOT NULL);
\echo '--- Không chỉ mục'
INSERT INTO orders_thu SELECT customer_name, status, created_at FROM orders LIMIT 500000;
TRUNCATE orders_thu;
INSERT INTO orders_thu SELECT customer_name, status, created_at FROM orders LIMIT 500000;
TRUNCATE orders_thu;
CREATE INDEX ON orders_thu (customer_name);
CREATE INDEX ON orders_thu (created_at);
CREATE INDEX ON orders_thu (customer_name, created_at);
\echo '--- Ba chỉ mục'
INSERT INTO orders_thu SELECT customer_name, status, created_at FROM orders LIMIT 500000;
TRUNCATE orders_thu;
INSERT INTO orders_thu SELECT customer_name, status, created_at FROM orders LIMIT 500000;
\timing off
SELECT pg_size_pretty(pg_table_size('orders_thu')) AS bang, pg_size_pretty(pg_indexes_size('orders_thu')) AS ba_chi_muc;
DROP TABLE orders_thu;
