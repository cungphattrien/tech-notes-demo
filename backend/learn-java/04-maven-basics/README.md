# Episode 4: Maven basics, the structure of a Java project and pom.xml

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

This is a small Maven project that prints a bill for quán Mộc (sample data, see `../../DOMAIN.md`). The calculation code comes from episode 3, placed in the package `vn.moc.orders`.

## Files

- `pom.xml`: declares the project (group, name, version), Java 25 and one library (Apache Commons Lang 3.22.0).
- `src/main/java/vn/moc/orders/OrderCalculator.java`: `calculateTotal` and `calculateDiscount`.
- `src/main/java/vn/moc/orders/App.java`: prints the bill, using `StringUtils` from Commons Lang to align columns.

## Requirements

JDK 25 and Maven 3.9 (tried with Eclipse Temurin 25.0.5 and Maven 3.9.16).

## Run

```bash
mvn package                       # compile and package target/order-app-1.0.0.jar
java -jar target/order-app-1.0.0.jar   # reports "no main manifest attribute": intended, see the post

mvn dependency:copy-dependencies  # copy the libraries into target/dependency
# Linux/macOS use ":" instead of ";" in the classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.orders.App
mvn dependency:tree               # the dependency tree of the project
```

The two mistakes in the post can be recreated by: moving `src/main/java` to `src/main` (Maven says `No sources to compile` yet still BUILD SUCCESS), or renaming `commons-lang3` to `commons-lang` in `pom.xml` (the artifact is not found).
