# Episode 23: Spring Boot unit tests with Mockito and MockMvc

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 22 (`../22-specification-auditing/`, Spring Boot 4.1.2, Mockito 5.23). The Mộc shop data is sample data.

## Changes from episode 22

- `OrderServiceTest`: a plain unit test with Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `verify`, `ArgumentCaptor`, `doThrow`), no Spring, no database. 6 tests for `cancelOrder` and `placeOrder`.
- `OrderControllerWebTest`: a `@WebMvcTest(OrderController.class)` slice test with `@MockitoBean` for the service and `JwtDecoder`, and `jwt()` from spring-security-test. 6 tests: 401 with ProblemDetail, JSON from the service, 404, validation 400, search parameters gathered into `OrderSearch`, a badly formatted date.
- `SecurityConfig` is split in three: `SecurityConfig` (filter chain, CORS, reading roles; adds `@EnableConfigurationProperties(CorsProperties.class)`), `TokenConfig` (key, JwtEncoder, JwtDecoder, Clock), `LoginConfig` (PasswordEncoder, AuthenticationManager, which needs the database). The slice test imports only `SecurityConfig`.
- `pom.xml`: loads Mockito as a Java agent for Surefire (the `maven-dependency-plugin` goal `properties` + `argLine`), removing the "self-attaching" warning.
- 97 tests in total.

## Run

```bash
# Unit tests and slice tests only: no Docker needed
mvn test -Dtest='OrderServiceTest,OrderControllerWebTest,DtoMapperTest'
# Everything (needs Docker for Testcontainers)
mvn test        # 97 test
```
