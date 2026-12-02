\echo 'A: BEGIN ISOLATION LEVEL REPEATABLE READ, đọc lần 1'
BEGIN ISOLATION LEVEL REPEATABLE READ;
SELECT so_luong FROM ton_kho WHERE mon = 'Bánh flan';
SELECT pg_sleep(2) \g /dev/null
\echo 'A: đọc lần 2 (B đã commit)'
SELECT so_luong FROM ton_kho WHERE mon = 'Bánh flan';
\echo 'A: thử sửa chính dòng mà B vừa sửa'
UPDATE ton_kho SET so_luong = so_luong - 1 WHERE mon = 'Bánh flan';
ROLLBACK;
