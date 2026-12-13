# Episode 13: equals, hashCode and toString in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 12 (`../12-composition/`). The quán Mộc data is sample data.

## Changes compared with episode 12

- `MenuItem`: `equals` compares `getClass()` (not `instanceof`), id, name and price; `hashCode` uses exactly those fields; `toString` is readable.
- `Drink`: `equals`/`hashCode` add the options, compared as a `Set` so the order they were chosen does not matter; `toString` prints the options.
- `Voucher` becomes a `record`: it gets `equals`, `hashCode` and `toString` automatically.
- `experiments/TryStats.java`: counts best-selling items with `HashMap<MenuItem, Integer>` and finds an item in a `HashSet`.
- `src/test/.../EqualsHashCodeTest.java`: 9 tests for the rules of `equals` and `hashCode`.

The intermediate stages of the post (nothing overridden yet; only `equals` overridden with `instanceof`) run on a temporary copy, and the code is in the post.

## Run

```bash
mvn test        # 33 test
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryStats
```
