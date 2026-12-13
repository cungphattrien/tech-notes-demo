# Episode 25: @Scheduled and @Async in Spring Boot

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 24 (`../24-integration-test/`, Spring Boot 4.1.2). The Mộc shop data is sample data. The email is simulated (nothing is really sent).

## Changes from episode 24

- `schedule/ScheduleConfig`: `@EnableScheduling`, can be turned off with `moc.schedule.enabled=false`.
- `schedule/OrderReminderJob`: every minute (`fixedDelay`), reminds about new orders that have waited over 15 minutes (writes the event `WAITING_REMINDER`, a WARN log), once per order.
- `schedule/TokenCleanupJob`: 3 a.m. Vietnam time (`cron` + `zone`), deletes expired refresh tokens with one DELETE statement.
- `AsyncConfig`: `@EnableAsync`.
- `email/ConfirmationEmail` (simulated, 2 seconds slow), `email/OrderPlaced` (the event), `email/SendEmailOnOrderPlaced` (`@Async` + `@TransactionalEventListener(AFTER_COMMIT)`). `OrderService.placeOrder` publishes the event instead of calling the email.
- Repository: `OrderRepository.findByStatusAndCreatedAtBetween`, `OrderEventRepository.existsByOrderIdAndType`, `RefreshTokenRepository.deleteExpiredBefore`.
- `application.yml`: `moc.schedule.enabled`, `moc.reminder.*`, `moc.token-cleanup.cron`, `moc.email.delay`.
- Test: `BackgroundJobTest` (6 tests, Awaitility for @Async), `OrderServiceTest` checks the event, `IntegrationTestBase` turns off the schedule and removes the email delay. 103 tests in total.

## Run

```bash
docker compose up -d
mvn test        # 103 test
mvn package
# a 5 second reminder period to see it quickly
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --moc.reminder.period=5s
```
