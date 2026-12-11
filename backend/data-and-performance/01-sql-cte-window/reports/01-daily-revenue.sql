-- Revenue per day, 01-10 Nov 2026, not counting cancelled orders.
SELECT o.created_at::date              AS day,
       count(DISTINCT o.id)            AS order_count,
       sum(l.quantity * l.unit_price)  AS revenue
FROM orders o
JOIN order_lines l ON l.order_id = o.id
WHERE o.status <> 'CANCELLED'
  AND o.created_at >= '2026-11-01' AND o.created_at < '2026-11-11'
GROUP BY o.created_at::date
ORDER BY day;
