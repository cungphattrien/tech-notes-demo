# Episode 26: JVM, heap and garbage collection in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`. This is the last episode of stage 1.

Continues from episode 25 (`../25-concurrency/`). The quán Mộc data is sample data.

## Changes compared with episode 25

- `DailyOrderBook.closeDay()`: returns every order and then removes them from the book; the order code keeps increasing.
- `experiments/`: `TryMemory` (max heap, garbage collector), `TryOutOfMemory` (a book that never removes orders: OutOfMemoryError with -Xmx64m), `TryCloseBooks` (1,000,000 orders with -Xmx64m thanks to closing the book), `TryHoldMemory` (holds 200,000 orders to look at with jcmd), `TryRecursion` (StackOverflowError).
- Tests: `CloseBooksTest` (2 tests). 135 tests in total.

## Run

```bash
mvn test        # 135 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Xmx64m -Xlog:gc -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryOutOfMemory
java -Xmx64m -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryCloseBooks
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryHoldMemory
jcmd <PID> GC.class_histogram    # in another window, while TryHoldMemory is waiting
```
