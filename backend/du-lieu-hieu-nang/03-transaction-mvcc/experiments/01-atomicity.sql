-- A customer orders 2 flans but only 1 is in stock. Step 2 (deduct stock) fails because of CHECK (quantity >= 0).
\echo '--- Without a transaction: every statement commits by itself'
INSERT INTO sold_orders (customer, item, quantity) VALUES ('Lan', 'Flan', 2);
UPDATE stock SET quantity = quantity - 2 WHERE item = 'Flan';
SELECT count(*) AS order_count FROM sold_orders;
DELETE FROM sold_orders;

\echo '--- With a transaction: BEGIN ... ROLLBACK'
BEGIN;
INSERT INTO sold_orders (customer, item, quantity) VALUES ('Lan', 'Flan', 2);
UPDATE stock SET quantity = quantity - 2 WHERE item = 'Flan';
SELECT count(*) AS order_count FROM sold_orders;
ROLLBACK;
SELECT count(*) AS order_count FROM sold_orders;
