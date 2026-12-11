-- The same report for the whole year (365 days, more than 139,000 orders), timed with \timing.
\timing on
WITH calendar AS (
    SELECT d::date AS day FROM generate_series(DATE '2025-12-01', DATE '2026-11-30', INTERVAL '1 day') AS d
), daily_revenue AS (
    SELECT calendar.day, COALESCE(sum(l.quantity * l.unit_price), 0) AS revenue
    FROM calendar
    LEFT JOIN orders o ON o.created_at::date = calendar.day AND o.status <> 'CANCELLED'
    LEFT JOIN order_lines l ON l.order_id = o.id
    GROUP BY calendar.day
)
SELECT count(*) AS day_count, sum(revenue) AS total,
       max(running_total) AS final_running_total
FROM (SELECT day, revenue, sum(revenue) OVER (ORDER BY day) AS running_total FROM daily_revenue) t;

-- Another query: the history of one customer.
SELECT count(*) AS order_count, sum(l.quantity * l.unit_price) AS total_amount
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.customer_name = 'Customer 123';
