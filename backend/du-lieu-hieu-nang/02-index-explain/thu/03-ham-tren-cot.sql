-- Có chỉ mục trên created_at rồi, nhưng viết điều kiện thế nào thì PostgreSQL mới dùng được nó?
CREATE INDEX idx_orders_ngay ON orders (created_at);
ANALYZE orders;
\echo '--- Cách 1: bọc cột trong hàm (created_at::date)'
\o /dev/null
SELECT count(*) FROM orders WHERE created_at::date = DATE '2026-06-15';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE created_at::date = DATE '2026-06-15';
\echo '--- Cách 2: so cột trần với một khoảng'
\o /dev/null
SELECT count(*) FROM orders WHERE created_at >= DATE '2026-06-15' AND created_at < DATE '2026-06-16';
\o
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE created_at >= DATE '2026-06-15' AND created_at < DATE '2026-06-16';
