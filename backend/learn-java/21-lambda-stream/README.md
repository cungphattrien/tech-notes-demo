# Episode 21: Lambda and Stream API in Java, calculating order revenue

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 20 (`../20-record-enum/`). The quán Mộc data is sample data.

## Changes compared with episode 20

- `OrderStatus.paid()` (PAID or DONE).
- `DailyOrderBook` rewritten with Stream: `orderOf` (filter, toList), `customersOfDay` (toMap with a merge function), `countByStatus` (groupingBy into an EnumMap, returns `Map<OrderStatus, Long>`), `bestSeller` and `popularCombo` (map). New methods: `revenue()`, `paidOrderStats()` (LongSummaryStatistics), `topSpender()` returns `Optional<CustomerSpend>`.
- Record `CustomerSpend(customerKey, totalAmount)`.
- `experiments/`: `TryLambda` (anonymous class, lambda, method reference, Predicate), `TryLazyStream` (a lazy stream, findFirst stops early), `TryStreamTraps` (reusing a stream, toMap with a duplicate key, an unmodifiable toList, parallel forEach into an ArrayList), `TryRevenue` (the end-of-day report).
- `compile-errors/VariableInLambda.java`: modifying a local variable inside a lambda (deliberately does not compile).
- Tests: `RevenueTest` (5 tests); `RecordEnumTest` is changed to use `Map<OrderStatus, Long>`.

## Run

```bash
mvn test        # 112 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryRevenue
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryLazyStream
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryStreamTraps
```

The result of `parallel forEach` in `TryStreamTraps` differs on every run (missing elements or an ArrayIndexOutOfBoundsException): that is exactly what it wants to show.
