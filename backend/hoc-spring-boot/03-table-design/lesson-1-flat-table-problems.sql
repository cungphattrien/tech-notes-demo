-- Update mistake: raise the price of cà phê sữa to 37000, but fix only the row of order 5 (today's order) and forget the old orders
UPDATE flat_orders SET item_price = 37000 WHERE item = 'Cà phê sữa' AND order_id = 5;

SELECT item, item_price, count(*) AS row_count FROM flat_orders WHERE item = 'Cà phê sữa' GROUP BY item, item_price ORDER BY item_price;

-- Insert mistake: we want to put the new item "Sinh tố bơ" on the menu before anyone has ordered it
INSERT INTO flat_orders (item, item_price) VALUES ('Sinh tố bơ', 52000);

-- Delete mistake: cancel order 3 for good, the only order with Trà đào
SELECT DISTINCT item FROM flat_orders ORDER BY item;
DELETE FROM flat_orders WHERE order_id = 3;
SELECT DISTINCT item FROM flat_orders ORDER BY item;
