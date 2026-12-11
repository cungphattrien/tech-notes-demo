-- Create a B-tree index on orders(customer_name), then run exactly the query of 01 again.
\timing on
CREATE INDEX idx_orders_customer ON orders (customer_name);
\timing off
ANALYZE orders;
\o /dev/null
SELECT count(*) AS so_dong, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id WHERE o.customer_name = 'Customer 123';
\o
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) AS so_dong, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.customer_name = 'Customer 123';
\di+ idx_orders_customer
