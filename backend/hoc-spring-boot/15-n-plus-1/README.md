# Episode 15: The N+1 query in JPA, why the order API gets slower and slower

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 14 (`../14-one-to-many/`, Spring Boot 4.1.2, Hibernate 7.4.13). The Mộc shop data is sample data.

## Changes from episode 14

- `OrderRepository.findFull(id)`: `left join fetch` of the lines and items, one SQL statement for one order. `OrderService` uses it to view, edit and delete lines.
- `application.yml`: `spring.jpa.properties.hibernate.default_batch_fetch_size: 20`, loads LAZY relationships in batches on the list page.
- `Order.lines`: added `@OrderBy("id")` so the order of item lines is stable.
- Test: `SqlCountTest` counts SQL statements with Hibernate Statistics (1 statement for one order, 4 statements for a page of 20 orders).

There is no new migration.

## Run

```bash
docker compose up -d
mvn test        # 31 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

The `dev` profile writes every SQL statement to `logs/order-api.log` (logger `org.hibernate.SQL`), so the number of SQL statements of each request can be counted.
