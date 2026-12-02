-- Đếm dòng món và tổng tiền các đơn của một khách, khi orders chưa có chỉ mục nào ngoài khóa chính.
-- Chạy hai lần: lần đầu bỏ kết quả (làm nóng cache), lần hai in ra.
\o /dev/null
SELECT count(*) AS so_dong, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id WHERE o.customer_name = 'Khách 123';
\o
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) AS so_dong, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.customer_name = 'Khách 123';
