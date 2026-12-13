# Episode 15: Builder, Factory and Strategy, three common design patterns in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 14 (`../14-solid/`). The quán Mộc data is sample data; the phone numbers and addresses in the code are fake.

## Changes compared with episode 14

- `Order.forCustomer(...)` returns an `Order.Builder`: a delivery order with an address, phone number and note; `build()` checks the fields that go together. The two old constructors are kept.
- `Menu` (Factory): the only place that holds the id, name and price of every item; `pick(code, options...)` returns a `Drink` or a `Pastry`.
- `ReceiptPrinter` receives a `Comparator<OrderLine>` (Strategy) to choose the print order; it also prints delivery information.
- `App`: uses all three, and adds a birthday promotion written as a lambda.
- `experiments/`: `DeliveryOrderManyParams`, `TryWrongParams` (passing the parameters in the wrong order), `TryMenu`.
- Tests: `DesignPatternTest` (9 tests); the contract test in `DiscountRuleTest` gains a lambda rule.

## Run

```bash
mvn test        # 68 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.App
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryMenu
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryWrongParams   # crashes: intended
```
