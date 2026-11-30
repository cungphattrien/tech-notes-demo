-- Chỉ cho máy dev và test: một tài khoản quản lý, mật khẩu "quan-ly-dev-456".
INSERT INTO users (username, password_hash, role) VALUES
    ('quan-ly', '{bcrypt}$2a$10$ok1lLnagQbBY3ehgY8Zx5.RpPAf5ezZxljCelV42C755VLgcRCRA.', 'QUAN_LY');
