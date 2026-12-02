-- Tạo chỉ mục B-tree trên orders(customer_name) rồi chạy lại đúng truy vấn của 01.
\timing on
CREATE INDEX idx_orders_khach ON orders (customer_name);
\timing off
ANALYZE orders;
\o /dev/null
SELECT count(*) AS so_dong, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id WHERE o.customer_name = 'Khách 123';
\o
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) AS so_dong, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.customer_name = 'Khách 123';
\di+ idx_orders_khach
