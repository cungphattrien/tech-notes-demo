-- Compare two ways of computing the running total over 359 selling days: subquery and window function. Timed with \timing.
\timing on
CREATE TEMP TABLE daily_rev AS
SELECT o.created_at::date AS day, sum(l.quantity * l.unit_price) AS revenue
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.status <> 'CANCELLED'
GROUP BY o.created_at::date;

SELECT count(*) AS day_count, max(running_total) AS final_running_total
FROM (SELECT a.day, (SELECT sum(b.revenue) FROM daily_rev b WHERE b.day <= a.day) AS running_total FROM daily_rev a) t;

SELECT count(*) AS day_count, max(running_total) AS final_running_total
FROM (SELECT day, sum(revenue) OVER (ORDER BY day) AS running_total FROM daily_rev) t;
