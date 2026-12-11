-- Count the order lines and the total amount of one customer's orders, when orders has no index except the primary key.
-- Runs twice: the first result is discarded (warms the cache), the second is printed.
\o /dev/null
SELECT count(*) AS so_dong, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id WHERE o.customer_name = 'Customer 123';
\o
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) AS so_dong, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.customer_name = 'Customer 123';
