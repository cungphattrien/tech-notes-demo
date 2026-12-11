-- Same result with a window function: SUM(...) OVER (ORDER BY day).
WITH daily_revenue AS (
    SELECT o.created_at::date AS day, sum(l.quantity * l.unit_price) AS revenue
    FROM orders o JOIN order_lines l ON l.order_id = o.id
    WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-11-01' AND o.created_at < '2026-11-11'
    GROUP BY o.created_at::date
)
SELECT day, revenue,
       sum(revenue) OVER (ORDER BY day) AS running_total
FROM daily_revenue
ORDER BY day;
