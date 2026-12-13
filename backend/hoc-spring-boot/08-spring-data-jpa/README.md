# Episode 8: Spring Data JPA, order CRUD with PostgreSQL

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 7 (`../07-logging/`, Spring Boot 4.1.2, Java 25). The menu and orders now live in PostgreSQL 17 instead of in memory. The tables and sample data come straight from episode 3 (`../03-table-design/schema.sql`, `sample-data.sql`); the Mộc shop data is sample data.

## Changes from episode 7

- `pom.xml`: added `spring-boot-starter-data-jpa` (Hibernate 7.4.13), the `postgresql` driver (42.7.14), and for tests: `spring-boot-testcontainers`, `testcontainers-postgresql` (2.0.5).
- `compose.yaml` and `db/`: PostgreSQL 17 for the dev machine, loads `db/01-schema.sql` and `db/02-sample-data.sql` automatically while the volume is empty.
- `MenuItem` goes from a `record` to an `@Entity`; `MenuRepository` extends `JpaRepository`; removed `InMemoryMenuRepository` and `practice/NoSpring.java` (the example of episode 4 used an in-memory repository).
- `MenuController`: added `POST /menu`, `PUT /menu/{id}`, `DELETE /menu/{id}`.
- `Order`, `OrderLine`, `OrderStatus`, `OrderRepository`, `OrderService`, `OrderController`: `GET /orders/{id}`, `GET /orders?customer=...`, `POST /orders`.
- `application.yml`: datasource connection, `ddl-auto: validate`. `application-dev.yml`: print SQL statements (`org.hibernate.SQL: DEBUG`).
- `TimingFilter`: fixes a bug from episode 7, a request that ends with an exception is now logged as `-> 500` instead of `-> 200`.
- Test: `TestcontainersConfiguration` (a real PostgreSQL in Docker for each test run) and `OrderControllerTest`.

## Requirements

JDK 17 or later (tried Temurin 25.0.5), Maven 3.9+ (tried 3.10.1), Docker (tried Docker Desktop, Docker Engine 29.9.3).

## Run

```bash
docker compose up -d          # PostgreSQL on port 5432
mvn test                      # 8 tests, each run starts its own PostgreSQL with Testcontainers
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

curl localhost:8081/menu/3
curl -X POST -H "Content-Type: application/json" --data-binary @new-item.json localhost:8081/menu
curl "localhost:8081/orders?customer=Mai"

docker compose down           # stop; add -v to also delete the data so it is reloaded from db/
```

On Windows, send JSON with Vietnamese text using `--data-binary @file.json` (a UTF-8 file) instead of typing it into the command, so curl does not garble the text.
