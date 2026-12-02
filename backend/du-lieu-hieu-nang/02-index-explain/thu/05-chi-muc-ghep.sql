-- Chỉ mục ghép (customer_name, created_at): thứ tự cột quyết định truy vấn nào dùng được.
DROP INDEX IF EXISTS idx_orders_ngay;
DROP INDEX IF EXISTS idx_orders_status;
\echo '--- A. khách + tháng 6, chỉ có chỉ mục đơn trên customer_name'
\o /dev/null
SELECT count(*) FROM orders WHERE customer_name = 'Khách 123' AND created_at >= DATE '2026-06-01' AND created_at < DATE '2026-07-01';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE customer_name = 'Khách 123' AND created_at >= DATE '2026-06-01' AND created_at < DATE '2026-07-01';
DROP INDEX idx_orders_khach;
CREATE INDEX idx_orders_khach_ngay ON orders (customer_name, created_at);
ANALYZE orders;
\echo '--- B. cùng truy vấn A, có chỉ mục ghép (customer_name, created_at)'
\o /dev/null
SELECT count(*) FROM orders WHERE customer_name = 'Khách 123' AND created_at >= DATE '2026-06-01' AND created_at < DATE '2026-07-01';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE customer_name = 'Khách 123' AND created_at >= DATE '2026-06-01' AND created_at < DATE '2026-07-01';
\echo '--- C. chỉ lọc theo ngày, vẫn chỉ có chỉ mục ghép (cột đầu là customer_name)'
\o /dev/null
SELECT count(*) FROM orders WHERE created_at >= DATE '2026-06-15' AND created_at < DATE '2026-06-16';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE created_at >= DATE '2026-06-15' AND created_at < DATE '2026-06-16';
