-- Xóa mọi chỉ mục tự tạo trong tập này để chạy lại từ đầu (khóa chính giữ nguyên).
DROP INDEX IF EXISTS idx_orders_khach;
DROP INDEX IF EXISTS idx_orders_ngay;
DROP INDEX IF EXISTS idx_orders_status;
DROP INDEX IF EXISTS idx_orders_khach_ngay;
DROP TABLE IF EXISTS orders_thu;
