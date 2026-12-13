# Episode 26: Calling an external API with RestClient, timeout and retry

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 25 (`../25-scheduled-async/`, Spring Boot 4.1.2, Spring Framework 7.0.10). The Mộc shop data is sample data. The delivery service is a fake program (`fake/FakeDelivery.java`), not any real service.

## Changes from episode 25

- `pom.xml`: added `spring-boot-starter-restclient`.
- `delivery/`: `DeliveryProperties` (`moc.delivery.url`, `connect-timeout`, `read-timeout`), `DeliveryConfig` (a RestClient that uses `JdkClientHttpRequestFactory` with timeouts, `@EnableResilientMethods`), `DeliveryService` (`@Retryable` retries at most 2 times, waits 300 ms then 600 ms, the `Idempotency-Key` header), `Shipment`, `DeliveryException`, `DeliveryController` (`POST /orders/{id}/delivery`, writes the event `DELIVERY`).
- `GlobalExceptionHandler`: 502 when the delivery service returns 5xx, 504 for a timeout or a lost connection.
- `fake/FakeDelivery.java`: a fake service on port 9090, runnable with one `java` command, with adjustable slowness, a number of first 503 responses, and `Idempotency-Key` support that can be turned on and off.
- Test: `DeliveryServiceTest` (5 tests, `MockRestServiceServer`). 108 tests in total.

## Run

```bash
docker compose up -d
mvn test        # 108 test
mvn package
# window 1: the fake delivery service (3 seconds slow, to see the 2 second timeout)
java fake/FakeDelivery.java --slow-ms=3000
# window 2: order-api
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
# window 3 (delivery.json is UTF-8; passing Vietnamese text straight with -d on Windows easily breaks the encoding)
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"cashier","password":"moc-dev-123"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
curl -s -X POST localhost:8081/orders/3/delivery -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" -d @delivery.json
```

Options of the fake service: `--slow-ms=N`, `--fail-first=N` (the first N requests return 503), `--support-key=false`.
