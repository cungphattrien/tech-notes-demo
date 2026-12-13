# Episode 22: Specification, projection and auditing in Spring Data JPA

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 21 (`../21-filter-cors-csrf/`, Spring Boot 4.1.2, Spring Data JPA 4.1.2, Hibernate 7.4). The Mộc shop data is sample data.

## Changes from episode 21

- `GET /orders` takes more search conditions (all optional): `customer`, `status` (several values), `from`, `to` (ISO, a half-open range `[from, to)`), `item` (several item codes, an order with at least one of the items), `createdBy`, `totalFrom` (the minimum total, compared with a subquery that has a sum). Gathered in the record `OrderSearch`.
- `OrderSpecs`: each condition is a `Specification<Order>`, combined with `Specification.allOf`; filtering by item uses `EXISTS` instead of a join (a join duplicates orders, drops orders from a page and gives a wrong total). `OrderRepository` also extends `JpaSpecificationExecutor<Order>`; removed `findByCustomerName`.
- `GET /orders/summary`: the same conditions, returns the `OrderSummary` projection (5 columns, no item lines) through `findBy(spec, q -> q.as(OrderSummary.class).page(pageable))`.
- Auditing: `AuditConfig` (`@EnableJpaAuditing`, an `AuditorAware` that takes the username from the SecurityContext and skips anonymous), `Order` has `@CreatedDate`, `@CreatedBy`, `@LastModifiedDate`, `@LastModifiedBy`; `createdAt` is no longer passed to the constructor. `Order.changed()` makes the order "dirty" when only an item line changes; `OrderService.dtoAfterFlush` flushes before building the DTO so the response has the right editor.
- Migration `V7__order_audit.sql`: `created_by`, `updated_at`, `updated_by` for the `orders` table.
- `OrderResponse` adds `createdBy`, `updatedAt`, `updatedBy`.
- Test: `FindOrdersTest` (7 tests: several conditions, the total, a null parameter in JPQL failing on PostgreSQL, a join duplicating orders, a typo in the field name, the summary with 2 SQL statements, no condition), `AuditingTest` (3 tests); `PersistenceContextTest` changes the number of UPDATE statements to 2; `FlywayMigrationTest` adds version 7. 85 tests in total.

## Run

```bash
docker compose up -d
mvn test        # 85 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"cashier","password":"moc-dev-123"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
# H%C3%B9ng is "Hùng" URL-encoded (UTF-8)
curl -s "localhost:8081/orders?customer=H%C3%B9ng&status=PAID&status=DONE&tu=2026-11-10T00:00&den=2026-11-12T00:00&mon=1&mon=3&sort=id,asc&size=2" \
  -H "Authorization: Bearer $TOKEN"
curl -s "localhost:8081/orders/summary?customer=H%C3%B9ng&status=PAID&size=2" -H "Authorization: Bearer $TOKEN"
```
