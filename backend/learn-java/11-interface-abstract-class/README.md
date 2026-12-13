# Episode 11: Interface and abstract class in Java, which one to choose

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 10 (`../10-inheritance-polymorphism/`). The quán Mộc data is sample data.

## Changes compared with episode 10

- `Sellable.java` (interface): `code()`, `description()`, `unitPrice()` and the default method `discountable()`.
- `MenuItem` becomes an `abstract class implements Sellable`: `unitPrice()` is `final` (base price + `surcharge()`), `surcharge()` is abstract.
- `Drink`, `IcedDrink`, `Pastry` implement `surcharge()` instead of overriding `unitPrice()`.
- `Voucher.java`: implements `Sellable`, does not extend `MenuItem`, `discountable()` returns `false`.
- `OrderLine` accepts `Sellable`, stores `code` (instead of `menuItemId`, because a voucher has no item id) and the `discountable` flag.
- `Order.addItem(Sellable, int)`, `Order.discountableTotal()`; the discount is only calculated on the discountable lines.
- `experiments/InheritedVoucher.java`, `TryVoucher.java`: compares a voucher that extends `MenuItem` with one that implements the interface.
- Removes the experiments of episode 10 that no longer compile (`ItemsByKind`, `TryItemsByKind`, `DrinkForgotOverride`).

## Run

```bash
mvn test        # 21 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.App
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryVoucher
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryPolymorphism
```
