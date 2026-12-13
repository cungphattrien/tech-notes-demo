# Episode 6: JUnit basics, write your first test for Java code

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episodes 4–5 (`../05-debug-stack-trace/`): keeps `App` and `OrderCalculator` (the calculation for quán Mộc, sample data, see `../../DOMAIN.md`), removes the debug classes, and adds automated tests with JUnit.

## Changes compared with episode 5

- `pom.xml`: adds `junit-jupiter` 6.1.3 (scope `test`) and declares `maven-surefire-plugin` 3.6.1.
- `OrderCalculator.calculateTotal`: throws `IllegalArgumentException` when the two arrays have different lengths.
- `ManualCheck.java`: checking with `main` and `println`, to compare with JUnit.
- `src/test/java/vn/moc/orders/OrderCalculatorTest.java`: 4 normal tests and 1 parameterised test (5 data sets), 9 runs in total.

## Requirements

JDK 25 and Maven 3.9 or later (tried with Eclipse Temurin 25.0.5 and Maven 3.10.1). JUnit 6 needs Java 17 or later.

## Run

```bash
mvn test                                    # run the tests: Tests run: 9, Failures: 0
mvn test -Dtest=OrderCalculatorTest#orderAtThresholdGetsDiscount   # run only one test
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orders.ManualCheck
```

## Recreate the mistakes in the post

- Change `>=` to `>` in `OrderCalculator.calculateDiscount`: `mvn test` reports 2 failing tests and `BUILD FAILURE`; `ManualCheck` prints `WRONG` but still exits with code 0.
- Rename `OrderCalculatorTest` to `KiemTraTinhDon`: Surefire does not recognise the test class, runs no test at all, and still reports `BUILD SUCCESS`.
- Move the test file to `src/main/java`: `mvn compile` reports `package org.junit.jupiter.api does not exist` because JUnit exists only in the `test` scope.
