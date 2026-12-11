\echo 'A: BEGIN (the default level READ COMMITTED), first read'
BEGIN;
SELECT quantity FROM stock WHERE item = 'Flan';
SELECT pg_sleep(2) \g /dev/null
\echo 'A: second read (B has committed)'
SELECT quantity FROM stock WHERE item = 'Flan';
COMMIT;
