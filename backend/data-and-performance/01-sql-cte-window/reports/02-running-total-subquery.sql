-- Running revenue since the start of the month, the "old" way: for every day, add up the previous days with a subquery.
WITH daily_revenue AS (
    SELECT o.created_at::date AS day, sum(l.quantity * l.unit_price) AS revenue
    FROM orders o JOIN order_lines l ON l.order_id = o.id
    WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-11-01' AND o.created_at < '2026-11-11'
    GROUP BY o.created_at::date
)
SELECT a.day, a.revenue,
       (SELECT sum(b.revenue) FROM daily_revenue b WHERE b.day <= a.day) AS running_total
FROM daily_revenue a
ORDER BY a.day;
