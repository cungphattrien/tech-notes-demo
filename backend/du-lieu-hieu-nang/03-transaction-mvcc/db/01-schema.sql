-- Bảng nhỏ để nhìn rõ từng dòng: tồn kho từng món và các đơn đã bán.
CREATE TABLE ton_kho (
    mon      TEXT PRIMARY KEY,
    so_luong INT  NOT NULL CHECK (so_luong >= 0)
);

CREATE TABLE don_hang (
    id       BIGSERIAL PRIMARY KEY,
    khach    TEXT      NOT NULL,
    mon      TEXT      NOT NULL REFERENCES ton_kho (mon),
    so_luong INT       NOT NULL CHECK (so_luong > 0)
);

INSERT INTO ton_kho (mon, so_luong) VALUES ('Bánh flan', 1), ('Cà phê sữa', 100);
