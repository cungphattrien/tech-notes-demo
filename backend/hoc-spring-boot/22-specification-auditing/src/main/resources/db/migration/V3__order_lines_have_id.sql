-- An item line becomes an entity of its own: it needs its own primary key.
-- Drop the composite primary key (order_id, menu_item_id), add an auto-increment id column (the existing lines are numbered at once),
-- and keep the old rule "each item has only one line in an order" with a UNIQUE constraint.
ALTER TABLE order_lines DROP CONSTRAINT order_lines_pkey;
ALTER TABLE order_lines ADD COLUMN id BIGSERIAL PRIMARY KEY;
ALTER TABLE order_lines ADD CONSTRAINT uq_order_lines_order_menu UNIQUE (order_id, menu_item_id);
