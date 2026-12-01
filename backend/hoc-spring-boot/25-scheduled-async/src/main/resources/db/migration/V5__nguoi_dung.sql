-- Tài khoản đăng nhập vào order-api (nhân viên của quán).
-- password_hash: mật khẩu đã băm bằng BCrypt, có tiền tố {bcrypt} của DelegatingPasswordEncoder.
-- Không bao giờ lưu mật khẩu gốc.
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      TEXT      NOT NULL UNIQUE,
    password_hash TEXT      NOT NULL,
    enabled       BOOLEAN   NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP NOT NULL DEFAULT now()
);
