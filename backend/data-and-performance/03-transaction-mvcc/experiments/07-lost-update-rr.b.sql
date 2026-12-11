SELECT pg_sleep(0.5) \g /dev/null
\echo 'B: read the stock, also see there is some left'
BEGIN ISOLATION LEVEL REPEATABLE READ;
SELECT quantity AS remaining FROM stock WHERE item = 'Flan' \gset
\echo 'B: remaining =' :remaining
SELECT pg_sleep(2) \g /dev/null
UPDATE stock SET quantity = :remaining - 1 WHERE item = 'Flan';
INSERT INTO sold_orders (customer, item, quantity) VALUES ('Minh', 'Flan', 1);
COMMIT;
\echo 'B: type COMMIT'
