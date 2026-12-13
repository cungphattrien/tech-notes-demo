-- For the dev machine and tests only: one manager account, password "quan-ly-dev-456".
INSERT INTO users (username, password_hash, role) VALUES
    ('manager', '{bcrypt}$2a$10$ok1lLnagQbBY3ehgY8Zx5.RpPAf5ezZxljCelV42C755VLgcRCRA.', 'MANAGER');
