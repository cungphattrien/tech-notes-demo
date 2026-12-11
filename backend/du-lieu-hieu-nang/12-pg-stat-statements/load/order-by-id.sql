\set id random(1, 1000000)
SELECT id, customer_name, status, total FROM orders WHERE id = :id;
