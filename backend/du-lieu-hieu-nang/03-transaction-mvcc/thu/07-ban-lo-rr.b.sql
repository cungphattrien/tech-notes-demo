SELECT pg_sleep(0.5) \g /dev/null
\echo 'B: đọc tồn kho, cũng thấy còn hàng'
BEGIN ISOLATION LEVEL REPEATABLE READ;
SELECT so_luong AS con_lai FROM ton_kho WHERE mon = 'Bánh flan' \gset
\echo 'B: còn lại =' :con_lai
SELECT pg_sleep(2) \g /dev/null
UPDATE ton_kho SET so_luong = :con_lai - 1 WHERE mon = 'Bánh flan';
INSERT INTO don_hang (khach, mon, so_luong) VALUES ('Minh', 'Bánh flan', 1);
COMMIT;
\echo 'B: gõ COMMIT'
