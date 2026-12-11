\echo 'A: read the stock, see there is some left, then wait (like code that reads into Java and writes later)'
BEGIN ISOLATION LEVEL REPEATABLE READ;
SELECT quantity AS remaining FROM stock WHERE item = 'Flan' \gset
\echo 'A: remaining =' :remaining
SELECT pg_sleep(1.5) \g /dev/null
UPDATE stock SET quantity = :remaining - 1 WHERE item = 'Flan';
INSERT INTO sold_orders (customer, item, quantity) VALUES ('Lan', 'Flan', 1);
COMMIT;
\echo 'A: type COMMIT'
