\echo 'B: sửa tồn kho từ 100 xuống 0 nhưng CHƯA commit'
BEGIN;
UPDATE ton_kho SET so_luong = 0 WHERE mon = 'Cà phê sữa';
SELECT pg_sleep(2.5) \g /dev/null
\echo 'B: rollback'
ROLLBACK;
