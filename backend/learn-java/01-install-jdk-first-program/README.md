# Episode 1: Install the JDK and run your first Java program

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

## Files

- `HelloMoc.java`: the first program, it prints a greeting and one order of quán Mộc.
- `HelloMocShort.java`: the same thing with the short syntax of Java 25.
- `EncodingCheck.java`: prints the text encoding settings Java is using, to find the cause when Vietnamese text is garbled.

## Requirements

JDK 25 (tried with Eclipse Temurin 25.0.5 on Windows 11). Check with `java --version`.

## Run

```bash
# Way 1: compile, then run
javac HelloMoc.java
java HelloMoc

# Way 2: run the source file directly (Java 11 and later)
java HelloMoc.java

# Vietnamese text garbled? Force the output to UTF-8
java -Dstdout.encoding=UTF-8 HelloMoc.java

# The short syntax of Java 25
java HelloMocShort.java
```

Use the syntax `java -Dstdout.encoding=UTF-8 …` when your terminal does not show accented letters correctly.
