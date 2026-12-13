# Episode 17: Collections in Java, List, Set, Map and how to choose

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 16 (`../16-string/`). The quán Mộc data is sample data.

## Changes compared with episode 16

- `DailyOrderBook`: the order book for the day. A `LinkedHashMap<Long, Order>` looks up by code and keeps the order they were received, an `ArrayDeque<Long>` is the preparation queue, `customersOfDay()` (each customer once, in the order they arrived), `quantityByItem()` (counts with `Map.merge`), `bestSeller(n)`, `removeEmptyOrders()` (uses `removeIf`).
- `experiments/`: `ListOrderBook` (the order code is the position in a List, wrong after a cancellation), `MeasureFindOrder` (measures lookup by code with a List and a HashMap), `TrySetOrder` (HashSet, LinkedHashSet, TreeSet), `TryRemoveInLoop` (ConcurrentModificationException and the case that skips an element without an error), `TryCollectionTraps` (List.of, Arrays.asList, remove(int) and remove(Object)), `TryOrderBook` (one morning at the shop).
- Test: `DailyOrderBookTest` (6 test).

## Run

```bash
mvn test        # 89 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.ListOrderBook
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryOrderBook
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.MeasureFindOrder
```

`ListOrderBook` deliberately ends with an `IndexOutOfBoundsException`. The timings of `MeasureFindOrder` depend on the machine; what is worth watching is how they grow when N is ten times bigger.
