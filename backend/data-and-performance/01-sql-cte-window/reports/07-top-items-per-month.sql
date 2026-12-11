-- Top 2 items by cups sold in each month (Sep-Nov 2026): rank inside a CTE, filter in the outer query.
WITH per_month AS (
    SELECT date_trunc('month', o.created_at)::date AS month, m.name, sum(l.quantity) AS cups
    FROM order_lines l
    JOIN menu_items m ON m.id = l.menu_item_id
    JOIN orders o ON o.id = l.order_id
    WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-09-01' AND o.created_at < '2026-12-01'
    GROUP BY 1, m.name
), ranked AS (
    SELECT month, name, cups,
           rank() OVER (PARTITION BY month ORDER BY cups DESC) AS rank_no
    FROM per_month
)
SELECT month, rank_no, name, cups
FROM ranked
WHERE rank_no <= 2
ORDER BY month, rank_no;
