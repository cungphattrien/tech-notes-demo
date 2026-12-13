# Episode 9: Class and object in Java, modelling an order and encapsulation

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 8 (`../08-git-branch-merge/`). Replaces the three loose arrays (item name, quantity, unit price) with classes named after `../../DOMAIN.md`. Quán Mộc and Mai's order are sample data.

## New files

- `MenuItem.java`, `OrderLine.java`, `Order.java`: `private` fields, validation in the constructor, `Order.getLines()` returns a read-only copy.
- `App.java`: prints the bill using `Order`.
- `experiments/PublicOrder.java`, `TryPublicOrder.java`: a class with `public` fields, three ways to corrupt the data.
- `experiments/OrderLeakingGetter.java`, `TryEncapsulation.java`: a getter that returns the inner list directly, compared with the read-only copy.
- `experiments/Reference.java`: two variables pointing at the same object, `==`, and the default `toString`.
- `src/test/.../OrderTest.java`: 4 test cho `Order`.

## Run

```bash
mvn test                                   # 15 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.App
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryPublicOrder   # crashes at the end: intended
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryEncapsulation
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.Reference
```
