# Episode 2: Variables and data types in Java

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

## Files

- `DataTypeTable.java`: prints the size and the largest and smallest values of the numeric types.
- `FirstOrder.java`: stores one order of quán Mộc in variables (see `../../DOMAIN.md`).
- `DataTypeErrors.java`: four common mistakes: `int` overflow, `double` getting money wrong, integer division, casting.
- `MoneyWithBigDecimal.java`: `BigDecimal` for money, and the trap of `new BigDecimal(0.1)`.
- `CompileError.java`: **deliberately does not compile**, so you can see the error message.

## Requirements

JDK 25 (tried with Eclipse Temurin 25.0.5).

## Run

```bash
java -Dstdout.encoding=UTF-8 DataTypeTable.java
java -Dstdout.encoding=UTF-8 FirstOrder.java
java -Dstdout.encoding=UTF-8 DataTypeErrors.java
java -Dstdout.encoding=UTF-8 MoneyWithBigDecimal.java
javac CompileError.java        # reports an error, this is intended
```

The `-Dstdout.encoding=UTF-8` flag makes Vietnamese text print correctly on Windows (see episode 1).
