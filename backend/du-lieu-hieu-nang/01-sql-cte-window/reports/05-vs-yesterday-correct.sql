-- Build a full calendar with generate_series, count days with no sales as 0, and only then use LAG.
WITH calendar AS (
    SELECT d::date AS day FROM generate_series(DATE '2026-11-01', DATE '2026-11-07', INTERVAL '1 day') AS d
), daily_revenue AS (
    SELECT calendar.day, COALESCE(sum(l.quantity * l.unit_price), 0) AS revenue
    FROM calendar
    LEFT JOIN orders o ON o.created_at::date = calendar.day AND o.status <> 'CANCELLED'
    LEFT JOIN order_lines l ON l.order_id = o.id
    GROUP BY calendar.day
)
SELECT day, revenue,
       lag(revenue) OVER (ORDER BY day) AS yesterday,
       round(100.0 * (revenue - lag(revenue) OVER (ORDER BY day))
             / NULLIF(lag(revenue) OVER (ORDER BY day), 0), 1) AS growth_pct
FROM daily_revenue
ORDER BY day;
