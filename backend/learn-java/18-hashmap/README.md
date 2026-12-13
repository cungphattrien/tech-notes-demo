# Episode 18: How HashMap works in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 17 (`../17-collections/`). The quán Mộc data is sample data.

## Changes compared with episode 17

- `DailyOrderBook.countByCombo()`: counts item combos per order, the key is `Set.copyOf(...)` (immutable, regardless of the order they were ordered).
- `experiments/`: `InsideHashMap` (FOR LEARNING ONLY: reads the inner bucket array of a HashMap with reflection), `TryInsideHashMap` (hashCode, bucket, the array growing 16 -> 32 -> 64...), `MeasureBadHashCode` (a constant hashCode, with and without Comparable), `TryMutatedKey` (a List key modified after it went into the map), `TryInitialCapacity` (`new HashMap<>(1000)` and `HashMap.newHashMap(1000)`).
- Tests: `DailyOrderBookTest` gains 2 tests (8 in total).

## Run

```bash
mvn test        # 91 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
# --add-opens is only needed for the experiments that use InsideHashMap
java -Dstdout.encoding=UTF-8 --add-opens java.base/java.util=ALL-UNNAMED -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryInsideHashMap
java -Dstdout.encoding=UTF-8 --add-opens java.base/java.util=ALL-UNNAMED -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.MeasureBadHashCode   # about 6 seconds
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryMutatedKey
java -Dstdout.encoding=UTF-8 --add-opens java.base/java.util=ALL-UNNAMED -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryInitialCapacity
```

The timings of `MeasureBadHashCode` depend on the machine; what is worth watching is the gap between the three kinds of key.
