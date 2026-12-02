-- Một khách đặt 2 bánh flan nhưng kho chỉ còn 1. Bước 2 (trừ kho) sẽ lỗi vì CHECK (so_luong >= 0).
\echo '--- Không dùng transaction: mỗi câu lệnh tự commit'
INSERT INTO don_hang (khach, mon, so_luong) VALUES ('Lan', 'Bánh flan', 2);
UPDATE ton_kho SET so_luong = so_luong - 2 WHERE mon = 'Bánh flan';
SELECT count(*) AS so_don FROM don_hang;
DELETE FROM don_hang;

\echo '--- Dùng transaction: BEGIN ... ROLLBACK'
BEGIN;
INSERT INTO don_hang (khach, mon, so_luong) VALUES ('Lan', 'Bánh flan', 2);
UPDATE ton_kho SET so_luong = so_luong - 2 WHERE mon = 'Bánh flan';
SELECT count(*) AS so_don FROM don_hang;
ROLLBACK;
SELECT count(*) AS so_don FROM don_hang;
