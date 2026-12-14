-- A small menu table. "version" goes up by one on every price change; the cache uses it to tell old from new.
CREATE TABLE menu_items (
    id      BIGINT PRIMARY KEY,
    name    TEXT   NOT NULL,
    price   BIGINT NOT NULL CHECK (price > 0),
    version BIGINT NOT NULL DEFAULT 1
);

-- 2,000 rows for the race experiment (one row per trial) and one row (id 0) for the hot key experiment.
INSERT INTO menu_items (id, name, price)
SELECT g, 'Item ' || g, 1000 FROM generate_series(0, 2000) AS g;
UPDATE menu_items SET name = 'Peach tea', price = 35000 WHERE id = 0;
