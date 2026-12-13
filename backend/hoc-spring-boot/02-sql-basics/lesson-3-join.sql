-- One order has several item lines: join three tables to see "who bought what, how many"
SELECT o.id AS order_id, o.customer_name AS customer, m.name AS item, l.quantity AS quantity
FROM orders o
JOIN order_lines l ON l.order_id = o.id
JOIN menu_items m ON m.id = l.menu_item_id
ORDER BY o.id, m.name;

-- Order number 6 has no item lines yet. JOIN (INNER JOIN) drops it:
SELECT o.id, o.customer_name, l.menu_item_id
FROM orders o
JOIN order_lines l ON l.order_id = o.id
WHERE o.id = 6;

-- LEFT JOIN keeps every order, and leaves the item columns empty (NULL) where there are no lines:
SELECT o.id, o.customer_name, l.menu_item_id
FROM orders o
LEFT JOIN order_lines l ON l.order_id = o.id
WHERE o.id = 6;

-- The total of each order (an empty order counts as 0)
SELECT o.id AS order_id, o.customer_name AS customer, COALESCE(SUM(l.quantity * m.price), 0) AS total
FROM orders o
LEFT JOIN order_lines l ON l.order_id = o.id
LEFT JOIN menu_items m ON m.id = l.menu_item_id
GROUP BY o.id, o.customer_name
ORDER BY o.id;
