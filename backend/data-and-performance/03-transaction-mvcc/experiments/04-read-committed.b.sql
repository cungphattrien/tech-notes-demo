SELECT pg_sleep(1) \g /dev/null
\echo 'B: sell the last flan and commit'
UPDATE stock SET quantity = 0 WHERE item = 'Flan';
