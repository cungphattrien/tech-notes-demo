\echo 'A: đọc tồn kho, thấy còn hàng, rồi chờ (giống code đọc ra Java rồi mới ghi)'
BEGIN ISOLATION LEVEL REPEATABLE READ;
SELECT so_luong AS con_lai FROM ton_kho WHERE mon = 'Bánh flan' \gset
\echo 'A: còn lại =' :con_lai
SELECT pg_sleep(1.5) \g /dev/null
UPDATE ton_kho SET so_luong = :con_lai - 1 WHERE mon = 'Bánh flan';
INSERT INTO don_hang (khach, mon, so_luong) VALUES ('Lan', 'Bánh flan', 1);
COMMIT;
\echo 'A: gõ COMMIT'
