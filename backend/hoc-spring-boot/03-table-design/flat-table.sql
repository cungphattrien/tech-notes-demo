-- The "put everything in one table" way: every row is one item in one order, repeating the customer name and the price.
CREATE TABLE flat_orders (
    order_id   INT  NOT NULL,
    customer    TEXT NOT NULL,
    item      TEXT NOT NULL,
    item_price  BIGINT NOT NULL,
    quantity INT  NOT NULL
);

INSERT INTO flat_orders (order_id, customer, item, item_price, quantity) VALUES
    (1, 'Lan',  'Cà phê sữa',  35000, 2),
    (1, 'Lan',  'Bánh mì que', 15000, 1),
    (2, 'Hùng', 'Bạc xỉu',     39000, 1),
    (3, 'Mai',  'Trà đào',     45000, 3),
    (3, 'Mai',  'Cà phê sữa',  35000, 1),
    (4, 'Nam',  'Bạc xỉu',     39000, 2),
    (5, 'Lan',  'Cà phê sữa',  35000, 1),
    (5, 'Lan',  'Cà phê đen',  29000, 2);
