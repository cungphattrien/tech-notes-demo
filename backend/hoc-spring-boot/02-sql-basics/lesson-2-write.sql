-- Add a new item; RETURNING shows the row just added (with the id the database assigned)
INSERT INTO menu_items (name, price) VALUES ('Sinh tố bơ', 52000) RETURNING id, name, price;

-- Change the price of an item: remember WHERE
UPDATE menu_items SET price = 37000 WHERE name = 'Cà phê sữa' RETURNING id, name, price;

-- Delete the item just added
DELETE FROM menu_items WHERE name = 'Sinh tố bơ' RETURNING id, name;

-- The database blocks bad data by itself: a negative price
INSERT INTO menu_items (name, price) VALUES ('Bad item', -5);

-- The database refuses to delete an item that is in an order
DELETE FROM menu_items WHERE name = 'Cà phê sữa';

-- The classic mistake: an UPDATE that forgets WHERE. Do it inside a transaction so you can go back.
BEGIN;
UPDATE menu_items SET price = price + 1000;
SELECT name, price FROM menu_items ORDER BY id;
ROLLBACK;
SELECT name, price FROM menu_items ORDER BY id;
