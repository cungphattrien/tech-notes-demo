# Episode 17: @Transactional in Spring, propagation, rollback and the self-invocation trap

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 16 (`../16-persistence-context/`, Spring Boot 4.1.2, Spring Framework 7.0.10, Hibernate 7.4.13). The Mộc shop data is sample data; the payment gateway is simulated and calls no real service.

## Changes from episode 16

- Migration `V4__order_event_log.sql`: the `order_events` table (the order log, `note` at most 200 characters). Entity `OrderEvent`, `OrderEventRepository`.
- `POST /orders/{orderId}/cancel` (body `{"reason": "..."}`, see `cancel-order.json`) and `GET /orders/{orderId}/events`.
- `Order.cancel()`: an order that is `DONE` or `CANCELLED` throws `CannotCancelException` (409).
- `PaymentGateway` (interface, `refund` throws the checked `PaymentException`), `FakePaymentGateway` (turn the error on with `moc.payment.simulate-error=true`). `PaymentException` returns 502.
- `EventLogService`: `log` (REQUIRED) and `logIndependently` (REQUIRES_NEW).
- `OrderService.cancelOrder`: `@Transactional(rollbackFor = PaymentException.class)`; the failed refund event is written with `eventLog.logIndependently` in another bean.
- Test: `CancelOrderTest` (5 tests), `TransactionalPitfallsTest` (3 tests: self-invocation, UnexpectedRollbackException when an error of a REQUIRED method is swallowed, and the REQUIRES_NEW version). `FlywayMigrationTest` adds version 4.

## Run

```bash
docker compose up -d
mvn test        # 47 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev \
  --moc.payment.simulate-error=true \
  --logging.level.org.springframework.orm.jpa.JpaTransactionManager=DEBUG
curl -X POST localhost:8081/orders/2/cancel -H "Content-Type: application/json" --data-binary @cancel-order.json
curl localhost:8081/orders/2
curl localhost:8081/orders/2/events
```

Turn on the DEBUG log of `JpaTransactionManager` to see which transaction is opened, joined, suspended (`Suspending`), committed or rolled back.
