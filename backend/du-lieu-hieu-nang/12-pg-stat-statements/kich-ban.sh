#!/bin/sh
# Chạy sau khi `docker compose up -d` xong và đã nạp dữ liệu (khoảng 1 phút). Cần docker.
PSQL="docker exec -i moc-pgss-db psql -U moc -d moc -P pager=off"
docker cp tai moc-pgss-db:/tmp/tai > /dev/null

tai() {   # chạy tải 20 giây: 4 kết nối, trộn bốn loại truy vấn theo tỉ lệ
  docker exec moc-pgss-db pgbench -n -U moc -d moc -c 4 -T 20 \
    -f /tmp/tai/don-theo-id.sql@60 -f /tmp/tai/tim-don-theo-khach.sql@10 \
    -f /tmp/tai/don-moi-nhat.sql@5 -f /tmp/tai/dem-theo-trang-thai.sql@1 2>&1 | grep -E "number of transactions actually processed|latency average = .* ms$|tps = |SQL script|transactions \\(" | sed "s#/tmp/tai/##"
}
top() {
  $PSQL -c "SELECT left(regexp_replace(query, '\s+', ' ', 'g'), 62) AS truy_van,
                   calls AS so_lan,
                   round(mean_exec_time::numeric, 2) AS tb_ms,
                   round((total_exec_time / 1000)::numeric, 1) AS tong_giay,
                   round((100 * total_exec_time / sum(total_exec_time) OVER ())::numeric, 1) AS phan_tram
            FROM pg_stat_statements
            WHERE query NOT ILIKE '%pg_stat_statements%' AND query ILIKE '%FROM orders%'
            ORDER BY total_exec_time DESC LIMIT 4"
}

$PSQL -qc "DROP INDEX IF EXISTS idx_orders_khach_moi, idx_orders_created_at" > /dev/null
echo "=== 1. Chạy tải lần 1 (chưa có index nào ngoài khóa chính) ==="
$PSQL -qc "SELECT pg_stat_statements_reset()" > /dev/null
tai
echo
echo "=== 2. Truy vấn nào tốn nhiều thời gian nhất (xếp theo tổng thời gian) ==="
top
echo
echo "=== 3. Kế hoạch của truy vấn đứng đầu ==="
$PSQL -c "EXPLAIN (ANALYZE, BUFFERS) SELECT id, status, total FROM orders WHERE customer_name = 'Khách 42' ORDER BY created_at DESC LIMIT 20" | grep -E "Scan|Sort|Buffers: shared|Execution Time|Rows Removed"
echo
echo "=== 4. Thêm index cho hai truy vấn đứng đầu, đo lại ==="
$PSQL -qc "CREATE INDEX idx_orders_khach_moi ON orders (customer_name, created_at DESC)" > /dev/null
$PSQL -qc "CREATE INDEX idx_orders_created_at ON orders (created_at)" > /dev/null
$PSQL -qc "ANALYZE orders" > /dev/null
$PSQL -qc "SELECT pg_stat_statements_reset()" > /dev/null
tai
echo
top
echo
$PSQL -c "EXPLAIN (ANALYZE, BUFFERS) SELECT id, status, total FROM orders WHERE customer_name = 'Khách 42' ORDER BY created_at DESC LIMIT 20" | grep -E "Scan|Sort|Buffers: shared|Execution Time"
