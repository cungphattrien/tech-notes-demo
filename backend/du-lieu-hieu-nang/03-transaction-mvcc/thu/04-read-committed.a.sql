\echo 'A: BEGIN (mức mặc định READ COMMITTED), đọc lần 1'
BEGIN;
SELECT so_luong FROM ton_kho WHERE mon = 'Bánh flan';
SELECT pg_sleep(2) \g /dev/null
\echo 'A: đọc lần 2 (B đã commit)'
SELECT so_luong FROM ton_kho WHERE mon = 'Bánh flan';
COMMIT;
