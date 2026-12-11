\echo 'A: start, ask for READ UNCOMMITTED (the SQL standard level that allows reading uncommitted data)'
BEGIN ISOLATION LEVEL READ UNCOMMITTED;
SELECT pg_sleep(1.5) \g /dev/null
\echo 'A: read the stock while B has changed it but not committed'
SELECT quantity FROM stock WHERE item = 'Milk coffee';
SELECT pg_sleep(1.5) \g /dev/null
COMMIT;
