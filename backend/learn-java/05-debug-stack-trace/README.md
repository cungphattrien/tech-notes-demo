# Episode 5: Debug Java and read a stack trace

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

The Maven project of episode 4 (`../04-maven-basics/`, calculates and prints the bill for quán Mộc, sample data) plus three classes for practising debugging.

## Added files

- `BuggyDiscount.java`: **has a deliberate logic bug**. It discounts per line instead of on the order total: Mai's order comes out at 156500 instead of 153000.
- `CorrectDiscount.java`: the fixed version, reusing `OrderCalculator`.
- `BrokenReceipt.java`: **deliberately crashes** with a `NullPointerException` wrapped in an `IllegalStateException`, to practise reading a stack trace.

## Requirements

JDK 25 and Maven 3.9 (tried with Eclipse Temurin 25.0.5 and Maven 3.9.16).

## Run

```bash
mvn package
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.BuggyDiscount
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.CorrectDiscount
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp target/classes vn.moc.orders.BrokenReceipt   # reports an error, this is intended
```

## Debug with jdb (the command-line debugger that ships with the JDK)

```bash
jdb -classpath target/classes vn.moc.orders.BuggyDiscount
> stop at vn.moc.orders.BuggyDiscount:13     # set a breakpoint at line 13
> run
main[1] locals                             # see the local variables
main[1] print lineTotal
main[1] where                              # see the method call stack
main[1] cont                               # continue to the next breakpoint
```

`mvn package` compiles with debug information (variable names, line numbers) by default, so `locals` can see variable names.
