-- Báo cáo doanh thu: so với hôm qua, trung bình 7 ngày, tỷ trọng so với tổng cả giai đoạn. 01-10/11/2026.
WITH lich AS (
    SELECT d::date AS ngay FROM generate_series(DATE '2026-11-01', DATE '2026-11-10', INTERVAL '1 day') AS d
), doanh_thu_ngay AS (
    SELECT lich.ngay, COALESCE(sum(l.quantity * l.unit_price), 0) AS doanh_thu
    FROM lich
    LEFT JOIN orders o ON o.created_at::date = lich.ngay AND o.status <> 'CANCELLED'
    LEFT JOIN order_lines l ON l.order_id = o.id
    GROUP BY lich.ngay
)
SELECT ngay, doanh_thu,
       sum(doanh_thu) OVER (ORDER BY ngay)                                             AS luy_ke,
       round(avg(doanh_thu) OVER (ORDER BY ngay ROWS BETWEEN 6 PRECEDING AND CURRENT ROW)) AS tb_7_ngay,
       round(100.0 * doanh_thu / sum(doanh_thu) OVER (), 1)                            AS ty_trong_pct
FROM doanh_thu_ngay
ORDER BY ngay;
