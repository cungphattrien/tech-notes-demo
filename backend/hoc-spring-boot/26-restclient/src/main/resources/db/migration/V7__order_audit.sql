-- Who created and who last edited the order, and when (Spring Data auditing fills these columns).
-- created_by may be empty: orders from before this migration do not know who created them.
-- updated_at of old orders is taken from created_at, and only then set NOT NULL, so the migration can run on a database that already has data.
ALTER TABLE orders
    ADD COLUMN created_by TEXT,
    ADD COLUMN updated_at TIMESTAMP,
    ADD COLUMN updated_by TEXT;

UPDATE orders SET updated_at = created_at;

ALTER TABLE orders ALTER COLUMN updated_at SET NOT NULL;
