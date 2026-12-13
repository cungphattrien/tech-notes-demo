# Episode 3: Designing the order tables: keys, relationships and normalization

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Uses the shared domain in `../../DOMAIN.md`. Compared with episode 2, `order_lines` gains a `unit_price` column (the price at order time), a foreign key with `ON DELETE CASCADE`, an index on `menu_item_id`, and item names are unique.

## Files

- `flat-table.sql`: the "put everything in one" table `flat_orders`, used for lesson 1 (a deliberately poor design).
- `lesson-1-flat-table-problems.sql`: three problems of a flat table: an update that misses rows, a new item that cannot be added, and a deleted order that takes the item with it.
- `schema.sql`, `sample-data.sql`: the three redesigned tables and the sample data (5 items, 6 orders, 8 item lines).
- `lesson-2-price-at-order-time.sql`: why `order_lines` must store `unit_price`.
- `lesson-3-keys-and-constraints.sql`: composite primary key, foreign key, UNIQUE, `ON DELETE CASCADE`, indexes.
- `run-sql.mjs`: runs a `.sql` file with PGlite (PostgreSQL running inside Node). The files before the last one only load tables and data; the last file is printed statement by statement.

## Requirements

Node.js 22 or later. Run `npm install` once to install PGlite 0.3.14.

## Run

```bash
npm install
node run-sql.mjs flat-table.sql lesson-1-flat-table-problems.sql
node run-sql.mjs schema.sql sample-data.sql lesson-2-price-at-order-time.sql
node run-sql.mjs schema.sql sample-data.sql lesson-3-keys-and-constraints.sql
```

Each run creates a new in-memory database, so the results are always the same. The SQL statements run unchanged on an installed PostgreSQL.
