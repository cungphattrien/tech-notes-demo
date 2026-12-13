# Episode 27: Cursor pagination, versioning and ETag

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 26 (`../26-restclient/`, Spring Boot 4.1.2, Spring Framework 7.0.10). The Mộc shop data is sample data. The dates in the `Deprecation` and `Sunset` headers are also examples of the demo.

## Changes from episode 26

- Cursor pagination: `GET /orders/page?size=20&after=<cursor>` (`Cursor`, `OrderPage`, two new query methods in `OrderRepository`, `OrderService.orderPage`).
- Versioning: the `API-Version` header (`spring.mvc.apiversion` in `application.yml`), the default version is 1.0. `GET /orders/{id}` has two versions: 1.0 (`total` is a number) and 2.0 (`total` is `{amount, unit}`, `OrderResponseV2`, `Money`). `ApiVersionConfig` adds the `Deprecation`, `Sunset` and `Link` headers for version 1.0.
- ETag for `GET /orders/{id}`: computed from `updated_at` (`OrderRepository.modifiedAt`); sending `If-None-Match` gets a 304 when the order is unchanged.
- CORS: allows the headers `API-Version` and `If-None-Match`, so JavaScript can read `ETag`.
- `pagination-drift.sh`: compares page-number pagination with cursor pagination when a new order is inserted in between.
- New tests: `CursorPaginationTest`, `ApiVersionTest`, `EtagTest`. Two old tests had to change: `SqlCountTest` (viewing one order is now 2 SQL statements) and `OrderControllerWebTest` (the fake service must return the modification time). 119 tests in total.

## Run

```bash
docker compose up -d
mvn test        # 119 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.port=8081
# another window:
./pagination-drift.sh
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"cashier","password":"moc-dev-123"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
curl -s localhost:8081/orders/3 -H "Authorization: Bearer $TOKEN"                          # version 1.0
curl -s localhost:8081/orders/3 -H "Authorization: Bearer $TOKEN" -H "API-Version: 2.0"    # version 2.0
```
