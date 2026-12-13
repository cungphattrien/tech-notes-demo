-- For the dev machine and tests only: one cashier account, password "moc-dev-123".
-- The hash is produced by PasswordEncoderFactories.createDelegatingPasswordEncoder().encode("moc-dev-123").
INSERT INTO users (username, password_hash) VALUES
    ('cashier', '{bcrypt}$2a$10$ftWTd.bRbjp.zQrRd2fS7.Ic.athGWkGOfm2GCKm91zxICCHjB3zO');
