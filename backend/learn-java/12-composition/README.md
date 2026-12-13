# Episode 12: Composition over inheritance in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 11 (`../11-interface-abstract-class/`). The quán Mộc data is sample data.

## Changes compared with episode 11

- `Option.java` (record): one option of a drink, made of a name and a surcharge; it has ready-made `LARGE_CUP`, `ICE`, `HOT`, `TAPIOCA`, `PEACH_JELLY`.
- `Drink`: drops the `largeCup` field and keeps a list of `Option` (passed with varargs); the surcharge is the sum of the option surcharges; blocks "both hot and iced".
- Removes `IcedDrink.java`: an iced drink is `new Drink(..., Option.ICE)`.
- `Combo.java`: implements `Sellable`, is made of several other `Sellable`, the combo price must be cheaper than buying separately, and no extra discount applies.
- `Order`, `OrderLine` do not change.

The inheritance attempt (`DoUongTranChau extends Drink`, `DoUongDaTranChau extends IcedDrink`) runs on the code of episode 11 and is in the post.

## Run

```bash
mvn test        # 24 test
mvn dependency:copy-dependencies
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.App
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.experiments.TryPolymorphism
```
