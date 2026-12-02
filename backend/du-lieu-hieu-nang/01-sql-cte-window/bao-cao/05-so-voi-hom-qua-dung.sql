-- Dựng lịch đủ ngày bằng generate_series, ngày không bán được tính là 0, rồi mới dùng LAG.
WITH lich AS (
    SELECT d::date AS ngay FROM generate_series(DATE '2026-11-01', DATE '2026-11-07', INTERVAL '1 day') AS d
), doanh_thu_ngay AS (
    SELECT lich.ngay, COALESCE(sum(l.quantity * l.unit_price), 0) AS doanh_thu
    FROM lich
    LEFT JOIN orders o ON o.created_at::date = lich.ngay AND o.status <> 'CANCELLED'
    LEFT JOIN order_lines l ON l.order_id = o.id
    GROUP BY lich.ngay
)
SELECT ngay, doanh_thu,
       lag(doanh_thu) OVER (ORDER BY ngay) AS hom_qua,
       round(100.0 * (doanh_thu - lag(doanh_thu) OVER (ORDER BY ngay))
             / NULLIF(lag(doanh_thu) OVER (ORDER BY ngay), 0), 1) AS tang_pct
FROM doanh_thu_ngay
ORDER BY ngay;
