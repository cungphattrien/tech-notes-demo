# Episode 24: java.time, order date and time and time zones

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 23 (`../23-file-json/`). The quán Mộc data is sample data.

## Changes compared with episode 23

- `Order`: adds `placedAt` (an Instant) and `recordPlacedAt(Instant)` (written once).
- `DailyOrderBook`: takes a `Clock` (a new constructor) and records the placed time on `receive`; adds `revenueByDay(ZoneId)` and `overdueOrder(Duration)`.
- `HappyHourDiscount`: works out happy hour in the shop's time zone (`SHOP_HOURS = Asia/Ho_Chi_Minh`), a new constructor takes a `ZoneId`; the old constructor is kept (it takes the time zone of the clock, wrong when the server runs UTC).
- `OrderJson` adds `placedAt`; `OrderStore` saves and reads back the placed time (Jackson 3 writes an Instant as an ISO-8601 string).
- `experiments/`: `TryOldDate` (Date, Calendar), `TrySameInstant` (Instant, ZonedDateTime, LocalDateTime on two machines), `TryHappyHour`, `TryRevenueByDay`, `TryFormatting` (yyyy and YYYY, 31/02, STRICT), `TryDuration` (Duration, Period, daylight saving time), `TryStorePlacedAt`.
- Tests: `TimeTest` (6 tests). 130 tests in total.

## Run

```bash
mvn test        # 130 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryHappyHour
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryRevenueByDay
```
