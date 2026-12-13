# Episode 10: Pagination and sorting with Spring Data

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 9 (`../09-flyway/`, Spring Boot 4.1.2, Java 25). The Mộc shop data is sample data.

## Changes from episode 9

- `db/sample-data/V2_1__many_sample_orders.sql`: 1,200 fake orders (only the `dev` profile and tests), generated with `generate_series`.
- `OrderRepository.findByCustomerName(String, Pageable)` returns `Page<Order>`; `OrderService.findOrders` uses `findAll(Pageable)` when there is no customer name.
- `GET /orders`: the `customer` parameter is optional, added `page`, `size`, `sort`; the default is the 20 newest orders (`@PageableDefault`).
- `application.yml`: `spring.data.web.pageable.serialization-mode: via-dto` and `max-page-size: 100`.
- Test: `OrderControllerTest` checks pagination, `FlywayMigrationTest` adds version 2.1.

## Run

```bash
docker compose up -d
mvn test                      # 12 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

curl "localhost:8081/orders?customer=Lan&size=2"
curl "localhost:8081/orders?customer=Lan&page=1&size=2&sort=createdAt,asc"
curl "localhost:8081/orders?size=100000"      # returns only 100
```
