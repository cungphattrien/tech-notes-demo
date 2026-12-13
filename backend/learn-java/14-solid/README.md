# Episode 14: SOLID in Java, five principles through order code

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 13 (`../13-equals-hashcode/`). The quán Mộc data is sample data.

## Changes compared with episode 13

- `DiscountRule` (an interface with the contract `0 <= discount <= discountableTotal`) and its implementations: `ThresholdDiscount`, `RegularCustomerDiscount`, `HappyHourDiscount` (takes a `Clock`), `FixedDiscount`, `BestOfDiscount` (picks the largest).
- `Order` receives a `DiscountRule` through the constructor; the old constructor uses `ThresholdDiscount.DEFAULT`.
- `ReceiptPrinter`: separates printing the receipt out of `App`.
- `NeedsPreparation` (a small interface) for `Drink` and `Pastry`; `PrepTimeEstimator` only accepts `NeedsPreparation`.
- `App`: wires the parts together, using a fixed `Clock` at 15:00 so the result is repeatable.
- `experiments/`: `IfDiscountCalculator`, `TryDiscountIf` (an if chain), `BrokenFixedDiscount` (breaks the contract), `FatInterface` (a fat interface).
- `src/test/.../DiscountRuleTest.java`: the contract test runs against every implementation, with happy hour at the boundary.

## Run

```bash
mvn test        # 56 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.App
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryDiscountIf
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.FatInterface   # crashes: intended
```
