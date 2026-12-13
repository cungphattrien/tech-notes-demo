# Episode 25: Multithreading in Java, race conditions, synchronized and ExecutorService

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 24 (`../24-java-time/`). The quán Mộc data is sample data.

## Changes compared with episode 24

- `DailyOrderBook`: every public method is `synchronized` (safe when the bar and the ordering page share it).
- `Inventory`: the remaining portions of an item sold in limited quantity; `takeOne` checks and subtracts in one `synchronized` step.
- `experiments/`: `TryCountAdding` (two threads both doing `++`), `TryOversell` (check then subtract: overselling without a lock), `TryConcurrentReceive` (an unlocked order book loses orders), `TryVolatile` and `TryVolatileCorrect` (a thread does not see the flag of another thread), `TryPreparation` (one after another, a pool of 4 threads, virtual threads, forgetting to shut down the ExecutorService).
- Tests: `ConcurrencyTest` (3 tests, 8 threads starting at the same moment). 133 tests in total.

## Run

```bash
mvn test        # 133 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryOversell
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryPreparation   # does not end by itself: Ctrl+C
```

The results of the multithreading experiment programs differ on every run and on every machine: that is exactly what they want to show.
