-- Cùng kết quả bằng window function: SUM(...) OVER (ORDER BY ngay).
WITH doanh_thu_ngay AS (
    SELECT o.created_at::date AS ngay, sum(l.quantity * l.unit_price) AS doanh_thu
    FROM orders o JOIN order_lines l ON l.order_id = o.id
    WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-11-01' AND o.created_at < '2026-11-11'
    GROUP BY o.created_at::date
)
SELECT ngay, doanh_thu,
       sum(doanh_thu) OVER (ORDER BY ngay) AS luy_ke
FROM doanh_thu_ngay
ORDER BY ngay;
