\echo 'A: bắt đầu, xin mức READ UNCOMMITTED (mức chuẩn SQL cho phép đọc dữ liệu chưa commit)'
BEGIN ISOLATION LEVEL READ UNCOMMITTED;
SELECT pg_sleep(1.5) \g /dev/null
\echo 'A: đọc tồn kho khi B đã sửa nhưng chưa commit'
SELECT so_luong FROM ton_kho WHERE mon = 'Cà phê sữa';
SELECT pg_sleep(1.5) \g /dev/null
COMMIT;
