SELECT pg_sleep(1) \g /dev/null
\echo 'B: bán cái bánh flan cuối cùng và commit'
UPDATE ton_kho SET so_luong = 0 WHERE mon = 'Bánh flan';
