# Episode 19: Generics and Optional in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 18 (`../18-hashmap/`). The quán Mộc data is sample data.

## Changes compared with episode 18

- `Counter<K>`: a generic counter (`add`, `countOf`, `all`, `most`). `DailyOrderBook.quantityByItem`, `countByCombo` and `bestSeller` use it.
- `DailyOrderBook.find` returns `Optional<Order>`, `nextToPrepare` returns `Optional<Long>` (they used to return `null`).
- `experiments/`: `TryRawType` (a List without a type, ClassCastException when reading), `TryWildcard` (`? extends`, `? super`, type erasure), `TryOptional` (map, orElse, orElseThrow and three traps).
- `compile-errors/`: two files that DELIBERATELY do not compile (Maven does not touch this folder), so you can see the compiler errors.
- Tests: `CounterTest` (3 tests); `DailyOrderBookTest` is changed to use Optional.

## Run

```bash
mvn test        # 94 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryRawType     # deliberately ends with a ClassCastException
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryWildcard
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryOptional
cd compile-errors && javac -encoding UTF-8 -cp ../target/classes -d ../target/error WrongElementType.java UnmodifiableList.java
```
