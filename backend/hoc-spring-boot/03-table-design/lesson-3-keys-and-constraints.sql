-- 1. Composite primary key: the same item cannot be written twice in one order
INSERT INTO order_lines (order_id, menu_item_id, quantity, unit_price) VALUES (1, 1, 5, 35000);

-- 2. Foreign key: an item line must point to a real order
INSERT INTO order_lines (order_id, menu_item_id, quantity, unit_price) VALUES (99, 1, 1, 35000);

-- 3. UNIQUE: two items with the same name cannot be added
INSERT INTO menu_items (name, price) VALUES ('Trà đào', 47000);

-- 4. An item that is in an order cannot be deleted (a foreign key blocks by default)
DELETE FROM menu_items WHERE name = 'Bạc xỉu';

-- 5. Deleting an order also deletes its item lines (ON DELETE CASCADE)
SELECT count(*) AS line_count_of_order_1 FROM order_lines WHERE order_id = 1;
DELETE FROM orders WHERE id = 1;
SELECT count(*) AS line_count_of_order_1 FROM order_lines WHERE order_id = 1;

-- 6. The indexes of order_lines
SELECT indexname FROM pg_indexes WHERE tablename = 'order_lines' ORDER BY indexname;
