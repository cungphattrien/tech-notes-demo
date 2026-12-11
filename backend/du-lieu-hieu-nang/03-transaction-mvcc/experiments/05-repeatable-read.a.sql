\echo 'A: BEGIN ISOLATION LEVEL REPEATABLE READ, first read'
BEGIN ISOLATION LEVEL REPEATABLE READ;
SELECT quantity FROM stock WHERE item = 'Flan';
SELECT pg_sleep(2) \g /dev/null
\echo 'A: second read (B has committed)'
SELECT quantity FROM stock WHERE item = 'Flan';
\echo 'A: try to update the very row B just updated'
UPDATE stock SET quantity = quantity - 1 WHERE item = 'Flan';
ROLLBACK;
