-- Vai trò của tài khoản: NHAN_VIEN (đặt, sửa, hủy đơn) hoặc QUAN_LY (thêm quyền sửa thực đơn, xem nhật ký).
-- Tài khoản đang có trở thành NHAN_VIEN, nên migration chạy được trên database đã có dữ liệu.
ALTER TABLE users
    ADD COLUMN role TEXT NOT NULL DEFAULT 'NHAN_VIEN' CHECK (role IN ('NHAN_VIEN', 'QUAN_LY'));

-- Refresh token: chuỗi ngẫu nhiên, chỉ lưu mã băm SHA-256 (lộ bảng này cũng không dùng được token).
-- Các cột thời gian là TIMESTAMPTZ (có múi giờ), khớp với kiểu Instant bên Java.
-- family: mọi token sinh ra từ cùng một lần đăng nhập. Một token cũ bị dùng lại thì thu hồi cả family.
CREATE TABLE refresh_tokens (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash TEXT      NOT NULL UNIQUE,
    family     UUID      NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at    TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_tokens_family ON refresh_tokens (family);
