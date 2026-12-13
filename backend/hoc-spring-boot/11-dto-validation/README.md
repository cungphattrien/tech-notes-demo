# Episode 11: DTOs, validation and OpenAPI in Spring Boot

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 10 (`../10-pagination/`, Spring Boot 4.1.2, Java 25). The Mộc shop data is sample data.

## Changes from episode 10

- `pom.xml`: added `spring-boot-starter-validation` (Hibernate Validator 9.1.5) and `springdoc-openapi-starter-webmvc-ui` 3.2.1.
- Package `dto`: `ItemRequest`, `PlaceOrderRequest`, `OrderLineRequest` (with `@NotBlank`, `@Positive`... constraints), `MenuItemResponse`, `OrderResponse`, `OrderLineResponse`, `OrderMapper`.
- The controller takes `@Valid @RequestBody` and returns DTOs instead of entities; an item line gains `name` and `lineTotal`.
- `OrderMapper` looks up item names for the whole page with one `findAllById` statement.
- `application-dev.yml`: `spring.web.error.include-binding-errors: always` (the new name in Spring Boot 4).
- `application-prod.yml`: turns off `/v3/api-docs` and Swagger UI.
- Test: `ValidationTest`.

## Run

```bash
docker compose up -d
mvn test        # 17 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
# Swagger UI: http://localhost:8081/swagger-ui.html ; JSON document: http://localhost:8081/v3/api-docs
```
