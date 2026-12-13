# Episode 10: Inheritance and polymorphism in Java, coffee, pastries and iced drinks

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 9 (`../09-class-and-object/`). `MenuItem` gains `unitPrice()` and `description()`, and has three subclasses (quán Mộc data is sample data):

- `Drink extends MenuItem`: a large cup adds 10,000 dong.
- `IcedDrink extends Drink`: adds 3,000 dong for the plastic cup, after the cup size has been counted.
- `Pastry extends MenuItem`: overrides nothing.

`OrderLine` copies `item.description()` and `item.unitPrice()` at order time and does not need to know what kind of item it is.

## Experiment files (`experiments/`)

- `ItemsByKind.java`, `TryItemsByKind.java`: one class for every item, told apart by a string; a mistyped kind silently loses the surcharge.
- `TryPolymorphism.java`: the same `unitPrice()` call on a variable of type `MenuItem`, each object runs the method of its own class.
- `DrinkForgotOverride.java`: a mistyped method name when overriding (`unitprice`), with no `@Override` so the compiler stays silent.

## Run

```bash
mvn test        # 19 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.App
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryItemsByKind
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryPolymorphism
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.DrinkForgotOverride
```
