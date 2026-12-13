# Episode 23: Reading and writing files and JSON in Java, NIO and Jackson

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 22 (`../22-exception/`). The quán Mộc data is sample data.

## Changes compared with episode 22

- `pom.xml`: adds Jackson 3 (`tools.jackson.core:jackson-databind:3.1.7`).
- `OrderStore`: saves the order book to a JSON file and reads it back. Safe writing: create the folder if it is missing, write to a temp file in the same folder, then `Files.move(..., ATOMIC_MOVE)`. Converts `Order` <-> `OrderJson` by hand; rebuilds an order through the Builder, `addItem`, `goTo`.
- The records `OrderJson`, `LineJson` (the shape of the file), `SavedItem` (a record that implements `Sellable` and keeps the price at order time).
- `Order.goTo(OrderStatus)`: goes from NEW to the target status by the rules (moved over from `OrderImporter`).
- `OrderImporter`: removes the BOM character (U+FEFF) at the start of a file saved from Excel.
- `experiments/`: `TryNio` (Path, writing to a folder that does not exist yet, createDirectories, Files.lines), `TryCharsets` (windows-1258 read as UTF-8, BOM), `TryJacksonWorks` (giving the Order straight to Jackson), `TryStoreOrder` (saves and reads back three orders), `TryHalfWrittenFile` (an error in the middle of writing: writing directly versus through a temp file), `TryUnknownJson` (an extra field, a wrong enum, a missing field, a syntax error).
- Tests: `OrderStoreTest` (5 tests), `OrderImporterTest` gains a BOM test. 124 tests in total.

## Run

Run in this folder (the experiment programs write into `data/`).

```bash
mvn test        # 124 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryStoreOrder
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryHalfWrittenFile
```
