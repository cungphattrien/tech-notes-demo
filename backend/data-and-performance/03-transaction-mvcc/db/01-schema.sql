-- Small tables so every row is easy to see: the stock of each item and the orders already sold.
CREATE TABLE stock (
    item      TEXT PRIMARY KEY,
    quantity INT  NOT NULL CHECK (quantity >= 0)
);

CREATE TABLE sold_orders (
    id       BIGSERIAL PRIMARY KEY,
    customer    TEXT      NOT NULL,
    item      TEXT      NOT NULL REFERENCES stock (item),
    quantity INT       NOT NULL CHECK (quantity > 0)
);

INSERT INTO stock (item, quantity) VALUES ('Flan', 1), ('Milk coffee', 100);
