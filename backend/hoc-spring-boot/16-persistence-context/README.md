# Episode 16: Hibernate from the inside, persistence context, dirty checking and flush

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 15 (`../15-n-plus-1/`, Spring Boot 4.1.2, Hibernate 7.4.13). The Mộc shop data is sample data.

## Changes from episode 15

- `PUT /orders/{orderId}/lines`: replaces all item lines (`OrderController.ReplaceLinesRequest`, `OrderService.replaceLines`, `Order.deleteAllLines`).
- `replaceLines` calls `orders.flush()` twice on purpose: after removing the old lines (so DELETE runs before INSERT, avoiding `uq_order_lines_order_menu`), and after adding the new lines (so the new lines have ids before the DTO is built).
- Test: `PersistenceContextTest` (6 tests: first-level cache, dirty checking, assigning the same value, auto flush before JPQL, a readOnly transaction), `ReplaceLinesTest` (2 tests, with a rollback case).

There is no new migration.

## Run

```bash
docker compose up -d
mvn test        # 39 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

The `dev` profile writes every SQL statement to `logs/order-api.log`. `PersistenceContextTest` prints the markers `===== ...` to the console together with the SQL log, to show which statement runs when.
