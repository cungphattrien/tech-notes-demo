-- Doanh thu từng ngày, 01-10/11/2026, không tính đơn đã hủy.
SELECT o.created_at::date              AS ngay,
       count(DISTINCT o.id)            AS so_don,
       sum(l.quantity * l.unit_price)  AS doanh_thu
FROM orders o
JOIN order_lines l ON l.order_id = o.id
WHERE o.status <> 'CANCELLED'
  AND o.created_at >= '2026-11-01' AND o.created_at < '2026-11-11'
GROUP BY o.created_at::date
ORDER BY ngay;
