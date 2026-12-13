# Episode 22: Exceptions in Java, checked, unchecked and try-with-resources

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 21 (`../21-lambda-stream/`). The quán Mộc data is sample data.

## Changes compared with episode 21

- `OrderImporter`: imports the end-of-shift order file (`customer name;code:quantity,...;status`), one order per line. A bad line becomes a `ErrorLine` (line number, content, reason), and the good lines are still imported. `importFile(Path)` uses try-with-resources and declares `throws IOException`.
- `BadOrderLineException`: a checked exception with the line number, the content and a cause (the original exception).
- The records `ErrorLine` and `ImportResult`.
- `data/morning-shift.txt`: a sample file with 9 orders, 6 of which have a deliberately bad line.
- `experiments/`: `TryImportWithStream` (one bad line stops the whole stream), `TrySwallowError` (catch Exception and ignore it, swallowing programming errors too), `TryClosingResources` (not closing, finally losing the original error, try-with-resources and suppressed), `TryImportAll` (imports the sample file, a missing file, a stack trace with Caused by).
- `compile-errors/`: `LambdaThrowsIOException`, `CatchOrder`, `MultiCatchParentChild` (deliberately do not compile).
- Test: `OrderImporterTest` (6 test).

## Run

Run the commands in this folder (the sample file is read by the relative path `data/morning-shift.txt`).

```bash
mvn test        # 118 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryImportAll
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryClosingResources
javac -d /tmp/lbd compile-errors/CatchOrder.java   # see the compile error
```
