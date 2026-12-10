CREATE TABLE don_hang (
    id      BIGSERIAL PRIMARY KEY,
    khach   TEXT        NOT NULL,
    mon     TEXT        NOT NULL,
    tao_luc TIMESTAMPTZ NOT NULL DEFAULT now()
);
