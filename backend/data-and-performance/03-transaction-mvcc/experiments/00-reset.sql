-- Put the data back to the start: exactly 1 flan left, no orders yet.
TRUNCATE sold_orders RESTART IDENTITY;
UPDATE stock SET quantity = 1 WHERE item = 'Flan';
UPDATE stock SET quantity = 100 WHERE item = 'Milk coffee';
