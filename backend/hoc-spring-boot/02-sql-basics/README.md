# Episode 2: Basic SQL, CRUD and JOIN for order data

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Uses the shared domain in `../../DOMAIN.md`: the tables `menu_items`, `orders`, `order_lines`.

## Files

- `schema.sql`: creates the three tables.
- `sample-data.sql`: 5 items, 6 orders (order 6 has no item lines yet, to show the difference between JOIN and LEFT JOIN) and 8 item lines.
- `lesson-1-select.sql`, `lesson-2-write.sql`, `lesson-3-join.sql`: the statements of the lesson.
- `run-sql.mjs`: runs a `.sql` file on PostgreSQL with PGlite (PostgreSQL running inside Node, no database to install) and prints the result in `psql` style.

## Requirements

Node.js 22 or later. Run `npm install` once to install PGlite 0.3.14.

## Run

```bash
npm install
node run-sql.mjs lesson-1-select.sql
node run-sql.mjs lesson-2-write.sql
node run-sql.mjs lesson-3-join.sql
```

Each run creates a new in-memory database and loads `schema.sql` and `sample-data.sql`, so the results are always the same.

## Want to use a real PostgreSQL

The SQL statements run unchanged on an installed PostgreSQL (for example with `psql -f schema.sql`, then `psql -f sample-data.sql`, then each lesson file). The way `psql` presents results is close to `run-sql.mjs`.
