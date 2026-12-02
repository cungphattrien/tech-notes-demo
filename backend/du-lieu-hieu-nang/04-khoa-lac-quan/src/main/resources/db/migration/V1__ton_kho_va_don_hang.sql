-- Tồn kho từng món và các đơn đã bán. phien_ban dùng cho khóa lạc quan (@Version).
CREATE TABLE ton_kho (
    mon       TEXT   PRIMARY KEY,
    so_luong  INT    NOT NULL CHECK (so_luong >= 0),
    phien_ban BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE don_hang (
    id       BIGSERIAL PRIMARY KEY,
    khach    TEXT NOT NULL,
    mon      TEXT NOT NULL REFERENCES ton_kho (mon),
    so_luong INT  NOT NULL CHECK (so_luong > 0)
);

INSERT INTO ton_kho (mon, so_luong) VALUES ('Bánh flan', 10);
