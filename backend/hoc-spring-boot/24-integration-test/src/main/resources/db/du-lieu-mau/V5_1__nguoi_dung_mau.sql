-- Chỉ cho máy dev và test: một tài khoản thu ngân, mật khẩu "moc-dev-123".
-- Mã băm sinh bằng PasswordEncoderFactories.createDelegatingPasswordEncoder().encode("moc-dev-123").
INSERT INTO users (username, password_hash) VALUES
    ('thu-ngan', '{bcrypt}$2a$10$ftWTd.bRbjp.zQrRd2fS7.Ic.athGWkGOfm2GCKm91zxICCHjB3zO');
