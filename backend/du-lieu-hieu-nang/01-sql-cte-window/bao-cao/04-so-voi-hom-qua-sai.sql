-- LAG lấy dòng đứng trước. Quán nghỉ ngày 04/11, nên "dòng trước" của 05/11 là 03/11, không phải hôm qua.
WITH doanh_thu_ngay AS (
    SELECT o.created_at::date AS ngay, sum(l.quantity * l.unit_price) AS doanh_thu
    FROM orders o JOIN order_lines l ON l.order_id = o.id
    WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-11-01' AND o.created_at < '2026-11-08'
    GROUP BY o.created_at::date
)
SELECT ngay, doanh_thu,
       lag(ngay)      OVER (ORDER BY ngay) AS dong_truoc,
       lag(doanh_thu) OVER (ORDER BY ngay) AS doanh_thu_dong_truoc
FROM doanh_thu_ngay
ORDER BY ngay;
