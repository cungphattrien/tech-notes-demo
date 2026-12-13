-- The role of the account: STAFF (place, edit, cancel orders) or MANAGER (also may edit the menu and view the event log).
-- Existing accounts become STAFF, so the migration can run on a database that already has data.
ALTER TABLE users
    ADD COLUMN role TEXT NOT NULL DEFAULT 'STAFF' CHECK (role IN ('STAFF', 'MANAGER'));

-- Refresh token: a random string, only the SHA-256 hash is stored (even if this table leaks the tokens cannot be used).
-- The time columns are TIMESTAMPTZ (with time zone), matching the Instant type in Java.
-- family: every token produced from the same login. If an old token is used again, the whole family is revoked.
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
