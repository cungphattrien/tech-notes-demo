-- One PostgreSQL server, four databases.
-- "shop" is used by the monolith; the other three belong to one service each.
CREATE DATABASE shop;
CREATE DATABASE order_db;
CREATE DATABASE inventory_db;
CREATE DATABASE payment_db;
