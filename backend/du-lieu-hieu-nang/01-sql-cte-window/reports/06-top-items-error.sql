-- Try filtering by rank directly in WHERE: PostgreSQL refuses.
SELECT m.name, sum(l.quantity) AS cups,
       rank() OVER (ORDER BY sum(l.quantity) DESC) AS rank_no
FROM order_lines l
JOIN menu_items m ON m.id = l.menu_item_id
JOIN orders o ON o.id = l.order_id
WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-11-01'
  AND rank() OVER (ORDER BY sum(l.quantity) DESC) <= 3
GROUP BY m.name;
