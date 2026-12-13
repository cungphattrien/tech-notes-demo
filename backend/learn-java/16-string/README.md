# Episode 16: String and StringBuilder in Java, why String is immutable

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 15 (`../15-design-pattern/`). The quán Mộc data is sample data; the phone numbers and addresses in the code are fake.

## Changes compared with episode 15

- `NameNormalizer`: `name` (Unicode NFC, removes extra spaces), `compareKey` (adds lowercase with `Locale.ROOT`), `phone` (removes spaces, dots, hyphens; changes +84 to 0; checks for 10 digits).
- `Order` stores the normalised customer name and address; `Order.Builder.phone` uses `NameNormalizer.phone`.
- `RegularCustomerDiscount` compares names by the normalised key: "lan", "Lan " and "Hùng" typed in NFD form are all recognised.
- `experiments/`: `TryImmutableString` (forgetting to assign the result, `==` and `equals`), `TryUnicode` (NFC and NFD), `MeasureConcat` (measures `+=` and `StringBuilder`).
- Test: `NameNormalizerTest` (15 test).

## Run

```bash
mvn test        # 83 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryImmutableString
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.TryUnicode
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.experiments.MeasureConcat   # about 7 seconds
```

The timings of `MeasureConcat` depend on the machine; what is worth watching is how they grow when N doubles.
