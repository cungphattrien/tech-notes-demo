-- Dữ liệu minh họa, sinh bằng công thức (không dùng random) nên ai chạy cũng ra đúng một kết quả.
-- Cùng 359 ngày bán như tập 1 (01/12/2025 đến 30/11/2026, nghỉ 16-20/02 và 04/11), nhưng mỗi ngày
-- nhiều đơn gấp 15 lần để bảng đủ lớn mà thấy chênh lệch giữa có và không có chỉ mục.
INSERT INTO menu_items (name, price) VALUES
    ('Cà phê sữa', 35000), ('Bạc xỉu', 39000), ('Trà đào', 45000), ('Bánh mì que', 15000),
    ('Cà phê đen', 29000), ('Trà sữa', 42000), ('Sinh tố bơ', 48000), ('Bánh flan', 20000);

WITH ngay AS (
    SELECT d::date AS ngay, row_number() OVER (ORDER BY d) AS stt
    FROM generate_series(DATE '2025-12-01', DATE '2026-11-30', INTERVAL '1 day') AS d
    WHERE d::date NOT BETWEEN DATE '2026-02-16' AND DATE '2026-02-20'
      AND d::date <> DATE '2026-11-04'
), moi AS (
    SELECT ngay, stt, k
    FROM ngay, LATERAL generate_series(1, 15 * (300 + (EXTRACT(ISODOW FROM ngay)::int * 20) + (stt::int % 17))) AS k
)
INSERT INTO orders (customer_name, status, created_at)
SELECT 'Khách ' || ((stt * 31 + k * 7919) % 3000),
       CASE WHEN (stt + k) % 12 = 0 THEN 'CANCELLED' ELSE 'DONE' END,
       ngay + TIME '07:00' + ((k * 37) % 600) * INTERVAL '1 minute'
FROM moi
ORDER BY ngay, k;

INSERT INTO order_lines (order_id, menu_item_id, quantity, unit_price)
SELECT o.id, m.id, 1 + (o.id % 3), m.price
FROM orders o JOIN menu_items m ON m.id = 1 + ((o.id * 13) % 8);

INSERT INTO order_lines (order_id, menu_item_id, quantity, unit_price)
SELECT o.id, m.id, 1, m.price
FROM orders o JOIN menu_items m ON m.id = 1 + ((o.id * 13 + 3) % 8)
WHERE o.id % 2 = 0;

ANALYZE;
