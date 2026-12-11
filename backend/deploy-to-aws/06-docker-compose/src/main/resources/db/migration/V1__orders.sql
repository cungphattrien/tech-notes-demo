CREATE TABLE orders (
    id         BIGSERIAL PRIMARY KEY,
    customer   TEXT        NOT NULL,
    item       TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
