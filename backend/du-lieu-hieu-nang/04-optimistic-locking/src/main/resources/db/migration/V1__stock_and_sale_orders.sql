-- The stock of each item and the orders already sold. version is used for the optimistic lock (@Version).
CREATE TABLE stock (
    item       TEXT   PRIMARY KEY,
    quantity  INT    NOT NULL CHECK (quantity >= 0),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE sale_orders (
    id       BIGSERIAL PRIMARY KEY,
    customer    TEXT NOT NULL,
    item      TEXT NOT NULL REFERENCES stock (item),
    quantity INT  NOT NULL CHECK (quantity > 0)
);

INSERT INTO stock (item, quantity) VALUES ('Flan', 10);
