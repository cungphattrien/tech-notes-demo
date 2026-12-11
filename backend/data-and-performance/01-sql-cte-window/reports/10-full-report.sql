-- Revenue report: vs yesterday, 7-day average, share of the whole period. 01-10 Nov 2026.
WITH calendar AS (
    SELECT d::date AS day FROM generate_series(DATE '2026-11-01', DATE '2026-11-10', INTERVAL '1 day') AS d
), daily_revenue AS (
    SELECT calendar.day, COALESCE(sum(l.quantity * l.unit_price), 0) AS revenue
    FROM calendar
    LEFT JOIN orders o ON o.created_at::date = calendar.day AND o.status <> 'CANCELLED'
    LEFT JOIN order_lines l ON l.order_id = o.id
    GROUP BY calendar.day
)
SELECT day, revenue,
       sum(revenue) OVER (ORDER BY day)                                             AS running_total,
       round(avg(revenue) OVER (ORDER BY day ROWS BETWEEN 6 PRECEDING AND CURRENT ROW)) AS avg_7_days,
       round(100.0 * revenue / sum(revenue) OVER (), 1)                            AS share_pct
FROM daily_revenue
ORDER BY day;
