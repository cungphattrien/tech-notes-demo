# Episode 4: Spring IoC and Dependency Injection, building the first order-api project

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

The `order-api` project was created at start.spring.io (Spring Boot 4.1.2, Maven, Java 25, the Spring Web dependency), then three domain classes from `../../DOMAIN.md` were added. From this episode on, every episode adds a part to `order-api`. The menu is kept in memory; episode 8 moves it to PostgreSQL.

## Files

- `pom.xml`: the Spring Boot project, inheriting `spring-boot-starter-parent`.
- `MenuItem` (record), `MenuRepository` (interface), `InMemoryMenuRepository`, `MenuService`, `MenuController`: the menu, three layers wired together by constructor injection.
- `PrintBeanList`: prints the beans Spring holds at startup (for learning only).
- `practice/NoSpring.java`: creates and wires the classes by hand with `new`, with a fake repository, no Spring needed.

## Requirements

JDK 17 or later (tried with Eclipse Temurin 25.0.5). Maven 3.9 installed, or use `./mvnw` (the Maven wrapper is in the folder).

## Run

```bash
mvn package                                              # compile, run tests, package target/order-api-0.0.1-SNAPSHOT.jar
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar
curl http://localhost:8080/menu
curl http://localhost:8080/menu/3
curl -i http://localhost:8080/menu/99                    # 404

# runs without Spring
java -Dstdout.encoding=UTF-8 -cp target/classes vn.moc.orderapi.practice.NoSpring
```

The two startup errors in the lesson are recreated by: deleting the `@Service` line in `MenuService`, or adding a second `@Repository` class that also implements `MenuRepository`.
