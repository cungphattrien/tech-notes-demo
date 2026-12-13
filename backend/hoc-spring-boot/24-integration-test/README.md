# Episode 24: Spring Boot integration tests with Testcontainers

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 23 (`../23-unit-test/`, Spring Boot 4.1.2, Testcontainers, PostgreSQL 17). The Mộc shop data is sample data. The application code (`src/main`) does not change; this episode only changes how the tests are organized.

## Changes from episode 23

- `IntegrationTestBase`: the common parent of every integration test (`@SpringBootTest` with one shared set of properties, `@AutoConfigureMockMvc`, `@Import` of TestcontainersConfiguration and ExperimentBean). 21 test classes extend it instead of declaring their own configuration.
- `ExperimentBean`: the experiment beans of `TransactionalPitfallsTest` moved out so they do not split off a separate context.
- `PersistenceContextTest`: removed the property that turned on its own SQL log (it split the context); turn the log on when needed with `-Dlogging.level.org.hibernate.SQL=DEBUG`.
- `OrderLineTest`: creates its own order through `POST /orders` and deletes it after each test, no longer editing orders of the sample data.
- `FindOrdersTest`: does not hardcode 603, it computes the real number of orders with an EXISTS count statement.

Measured on the author's machine: before, 6 contexts, 5 PostgreSQL containers, 44 seconds; after, 2 contexts (one is `@WebMvcTest`), 1 container, about 20–24 seconds. 97 tests.

## Run

```bash
mvn test                                                         # 97 tests, needs Docker
mvn test -Dlogging.level.org.springframework.test.context.cache=DEBUG   # print context cache statistics
mvn test -Dsurefire.runOrder=random                              # run the classes in random order
```
