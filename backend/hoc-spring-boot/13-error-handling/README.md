# Episode 13: Global error handling in Spring Boot, @RestControllerAdvice and ProblemDetail

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 12 (`../12-lombok-mapstruct/`, Spring Boot 4.1.2, Java 25). The Mộc shop data is sample data.

## Changes from episode 12

- Package `errors`: `NotFoundException` (404), `ItemNotFoundException` (422), and `GlobalExceptionHandler` (`@RestControllerAdvice extends ResponseEntityExceptionHandler`) turn every error into a ProblemDetail (`application/problem+json`), with a `requestId` taken from the MDC.
- `GlobalExceptionHandler` handles: validation (400 with `errors`), a missing item (422), a wrong `sort` (400), a UNIQUE or foreign key violation (409, the constraint name turned into a message), every other error (500, the stack trace goes to the log and the client gets only a generic sentence).
- `messages.properties`: the messages for the standard Spring MVC errors.
- The controller throws `NotFoundException` instead of returning an empty 404; `OrderService` throws `ItemNotFoundException`.
- DTO: the validation messages are written in English; `PlaceOrderRequest.lines` uses `@NotNull` + `@Size(min = 1)` instead of `@NotEmpty` + `@Size(min = 1)` (to avoid two errors with the same meaning).
- Test: `ErrorHandlingTest`, `DeleteItemTest` (no `@Transactional`, see the comment in the file).

## Run

```bash
docker compose up -d
mvn test        # 26 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
curl -i "localhost:8081/orders/99999"
```
