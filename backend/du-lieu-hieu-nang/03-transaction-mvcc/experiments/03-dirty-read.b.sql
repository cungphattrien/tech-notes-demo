\echo 'B: change the stock from 100 to 0 but do NOT commit yet'
BEGIN;
UPDATE stock SET quantity = 0 WHERE item = 'Milk coffee';
SELECT pg_sleep(2.5) \g /dev/null
\echo 'B: rollback'
ROLLBACK;
