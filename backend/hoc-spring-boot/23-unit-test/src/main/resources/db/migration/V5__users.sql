-- The login accounts of order-api (the shop's staff).
-- password_hash: the password hashed with BCrypt, with the {bcrypt} prefix of DelegatingPasswordEncoder.
-- Never store the original password.
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      TEXT      NOT NULL UNIQUE,
    password_hash TEXT      NOT NULL,
    enabled       BOOLEAN   NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP NOT NULL DEFAULT now()
);
