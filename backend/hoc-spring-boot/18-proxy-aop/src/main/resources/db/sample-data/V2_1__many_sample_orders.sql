-- For the dev machine and tests only: add 1,200 fake orders to try pagination.
-- Customer names rotate over 8 people, statuses rotate over 4 kinds, each order 17 minutes after the previous one from 04/11/2026.
INSERT INTO orders (customer_name, status, created_at)
SELECT (ARRAY['Lan', 'Hùng', 'Mai', 'Nam', 'Phúc', 'Thảo', 'Bảo', 'Vy'])[1 + (g % 8)],
       (ARRAY['NEW', 'PAID', 'DONE', 'CANCELLED'])[1 + (g % 4)],
       TIMESTAMP '2026-11-04 07:00' + g * INTERVAL '17 minutes'
FROM generate_series(1, 1200) AS g;

-- Each new order has one item line; an order with an even id has a second line (another item). The unit price is the current price.
INSERT INTO order_lines (order_id, menu_item_id, quantity, unit_price)
SELECT o.id, m.id, 1 + (o.id % 3), m.price
FROM orders o JOIN menu_items m ON m.id = 1 + (o.id % 5)
WHERE o.id > 6;

INSERT INTO order_lines (order_id, menu_item_id, quantity, unit_price)
SELECT o.id, m.id, 1, m.price
FROM orders o JOIN menu_items m ON m.id = 1 + ((o.id + 2) % 5)
WHERE o.id > 6 AND o.id % 2 = 0;
