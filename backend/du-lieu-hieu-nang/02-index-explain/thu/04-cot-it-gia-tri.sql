-- Chỉ mục trên cột chỉ có hai giá trị (status): giúp được tới đâu?
CREATE INDEX idx_orders_status ON orders (status);
ANALYZE orders;
SELECT status, count(*) AS so_don, round(100.0 * count(*) / sum(count(*)) OVER (), 1) AS phan_tram FROM orders GROUP BY status ORDER BY status;
\echo '--- status = DONE (khoảng 92 phần trăm số dòng)'
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE status = 'DONE';
\echo '--- status = CANCELLED (khoảng 8 phần trăm số dòng)'
EXPLAIN (ANALYZE) SELECT count(*) FROM orders WHERE status = 'CANCELLED';
