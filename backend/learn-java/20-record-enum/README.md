# Episode 20: record, enum and immutability in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 19 (`../19-generics-optional/`). The quán Mộc data is sample data.

## Changes compared with episode 19

- `OrderStatus` (an enum, named after `backend/DOMAIN.md`): `NEW`, `PAID`, `DONE`, `CANCELLED`, with `description()`, `next()` (a switch expression, `EnumSet`) and `canMoveTo(...)`.
- `Order`: a `status` field (default `NEW`), `getStatus()`, and `moveTo(...)` which checks the status transition rules.
- The record `BestSeller(name, quantity)` (a compact constructor validates the data) replaces `Map.Entry` in `DailyOrderBook.bestSeller`.
- The record `BestSellerCombo(item, orderCount)` copies `Set.copyOf(item)` on creation; `DailyOrderBook.popularCombo(n)`, `countByStatus()` (EnumMap).
- `experiments/`: `StatusAsString` (the status is a string: "done" and "DONE " can still be cancelled), `TryEnum`, `TryRecord`, `BestSellerClassStyle` (MonBanChay written as a normal class, 51 lines, to compare).
- `compile-errors/`: `MissingStatus` (a switch missing CANCELLED), `ModifyRecord` (assigning to a field of a record). Maven does not compile this folder.
- Tests: `RecordEnumTest` (13 tests, including 8 status transition cases).

## Run

```bash
mvn test        # 107 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.StatusAsString
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryEnum
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryRecord
cd compile-errors && javac -encoding UTF-8 -cp ../target/classes -d ../target/error MissingStatus.java ModifyRecord.java
```
