-- The total of order 1 and order 3 before the price change: by the current item price (m.price) and by the price at order time (l.unit_price)
SELECT o.id AS order_id, SUM(l.quantity * m.price) AS by_current_price, SUM(l.quantity * l.unit_price) AS by_order_price
FROM orders o JOIN order_lines l ON l.order_id = o.id JOIN menu_items m ON m.id = l.menu_item_id
WHERE o.id IN (1, 3) GROUP BY o.id ORDER BY o.id;

-- On 4 Nov the shop raised the price of cà phê sữa from 35000 to 37000
UPDATE menu_items SET price = 37000 WHERE name = 'Cà phê sữa';

SELECT o.id AS order_id, SUM(l.quantity * m.price) AS by_current_price, SUM(l.quantity * l.unit_price) AS by_order_price
FROM orders o JOIN order_lines l ON l.order_id = o.id JOIN menu_items m ON m.id = l.menu_item_id
WHERE o.id IN (1, 3) GROUP BY o.id ORDER BY o.id;
