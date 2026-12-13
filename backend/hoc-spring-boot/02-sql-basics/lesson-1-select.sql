-- Read the whole item table
SELECT * FROM menu_items;

-- Only some columns, filtered, sorted by price descending
SELECT name, price FROM menu_items WHERE price >= 35000 ORDER BY price DESC;

-- Filter by text: items whose name starts with "Cà phê"
SELECT name FROM menu_items WHERE name LIKE 'Cà phê%';

-- The two cheapest items
SELECT name, price FROM menu_items ORDER BY price LIMIT 2;

-- Count the orders, then count by each status
SELECT count(*) AS order_count FROM orders;
SELECT status, count(*) AS order_count FROM orders GROUP BY status ORDER BY status;
