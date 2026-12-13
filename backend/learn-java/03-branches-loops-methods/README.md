# Episode 3: Branches, loops and methods in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Uses the shared domain in `../../DOMAIN.md`: prices are `long` (dong), and the rule is "an order of 100,000 dong or more gets 10% off".
The three orders in the post (Lan, Mai, Bảo) are sample data of quán Mộc.

## Files

- `ManualOrderCalc.java`: the naive way, everything sits in `main` and is copied three times. It has a deliberate boundary bug (`>` instead of `>=`).
- `LoopBugs.java`: a `for` loop that runs one time too many and throws `ArrayIndexOutOfBoundsException`. **Deliberately buggy.**
- `PassByValue.java`: Java passes arguments by value; why changing a number has no effect but changing an array element does.
- `OrderCalculator.java`: the version split into methods (`calculateTotal`, `calculateDiscount`, `missingItemCount`, `allowStatusChange`).

## Requirements

JDK 25 (tried with Eclipse Temurin 25.0.5).

## Run

```bash
java -Dstdout.encoding=UTF-8 ManualOrderCalc.java
java -Dstdout.encoding=UTF-8 OrderCalculator.java
java -Dstdout.encoding=UTF-8 PassByValue.java
java -Dstdout.encoding=UTF-8 LoopBugs.java      # reports an error, this is intended
```
