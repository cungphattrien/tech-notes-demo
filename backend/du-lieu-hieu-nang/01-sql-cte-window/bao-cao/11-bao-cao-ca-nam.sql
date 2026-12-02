-- Cùng báo cáo, chạy cho cả năm (365 ngày, hơn 139.000 đơn), đo thời gian bằng \timing.
\timing on
WITH lich AS (
    SELECT d::date AS ngay FROM generate_series(DATE '2025-12-01', DATE '2026-11-30', INTERVAL '1 day') AS d
), doanh_thu_ngay AS (
    SELECT lich.ngay, COALESCE(sum(l.quantity * l.unit_price), 0) AS doanh_thu
    FROM lich
    LEFT JOIN orders o ON o.created_at::date = lich.ngay AND o.status <> 'CANCELLED'
    LEFT JOIN order_lines l ON l.order_id = o.id
    GROUP BY lich.ngay
)
SELECT count(*) AS so_ngay, sum(doanh_thu) AS tong,
       max(luy_ke) AS luy_ke_cuoi
FROM (SELECT ngay, doanh_thu, sum(doanh_thu) OVER (ORDER BY ngay) AS luy_ke FROM doanh_thu_ngay) t;

-- Một truy vấn khác: lịch sử của một khách.
SELECT count(*) AS so_don, sum(l.quantity * l.unit_price) AS tong_tien
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.customer_name = 'Khách 123';
