-- Drop every index created in this part to start over (primary keys stay).
DROP INDEX IF EXISTS idx_orders_customer;
DROP INDEX IF EXISTS idx_orders_day;
DROP INDEX IF EXISTS idx_orders_status;
DROP INDEX IF EXISTS idx_orders_customer_day;
DROP TABLE IF EXISTS orders_test;
