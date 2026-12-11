-- LAG takes the previous row. The shop was closed on 4 Nov, so the "previous row" of 5 Nov is 3 Nov, not yesterday.
WITH daily_revenue AS (
    SELECT o.created_at::date AS day, sum(l.quantity * l.unit_price) AS revenue
    FROM orders o JOIN order_lines l ON l.order_id = o.id
    WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-11-01' AND o.created_at < '2026-11-08'
    GROUP BY o.created_at::date
)
SELECT day, revenue,
       lag(day)      OVER (ORDER BY day) AS previous_row,
       lag(revenue) OVER (ORDER BY day) AS previous_row_revenue
FROM daily_revenue
ORDER BY day;
