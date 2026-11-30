-- Ai tạo, ai sửa đơn lần cuối và lúc nào (Spring Data auditing điền các cột này).
-- created_by để trống được: các đơn có trước migration này không biết ai tạo.
-- updated_at của đơn cũ lấy bằng created_at, rồi mới đặt NOT NULL, để migration chạy được trên database đã có dữ liệu.
ALTER TABLE orders
    ADD COLUMN created_by TEXT,
    ADD COLUMN updated_at TIMESTAMP,
    ADD COLUMN updated_by TEXT;

UPDATE orders SET updated_at = created_at;

ALTER TABLE orders ALTER COLUMN updated_at SET NOT NULL;
