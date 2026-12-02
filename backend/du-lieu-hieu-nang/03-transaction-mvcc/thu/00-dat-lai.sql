-- Đưa dữ liệu về lúc đầu: còn đúng 1 cái bánh flan, chưa có đơn nào.
TRUNCATE don_hang RESTART IDENTITY;
UPDATE ton_kho SET so_luong = 1 WHERE mon = 'Bánh flan';
UPDATE ton_kho SET so_luong = 100 WHERE mon = 'Cà phê sữa';
