# Episode 21: Filter chain, CORS and CSRF in Spring Security

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 20 (`../20-refresh-token/`, Spring Boot 4.1.2, Spring Security 7.1.2). The Mộc shop data is sample data.

## Changes from episode 20

- `SecurityConfig`: `.cors(...)` and the `CorsConfigurationSource` bean (origins from `moc.cors.allowed-origins`, the methods and headers the API uses, exposes `X-Request-Id` and `Location`, the preflight is remembered for 1 hour); the 401 and 403 produced inside the filter chain go through `SecurityErrorHandler`; a comment explains why CSRF is off.
- `SecurityErrorHandler`: an AuthenticationEntryPoint and AccessDeniedHandler that write a ProblemDetail (with `requestId`) and keep the `WWW-Authenticate` header of the Bearer standard.
- `CorsProperties` (`moc.cors.*`); `application.yml` adds `moc.cors.allowed-origins: http://localhost:5173`.
- Test: `FilterCorsCsrfTest` (7 tests: the filter list, preflight, a foreign origin, headers on a real response, 401 and 403 with ProblemDetail, POST needs no CSRF token).

There is no new migration.

## Run

```bash
docker compose up -d
mvn test        # 75 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev \
  --logging.level.org.springframework.security.web.DefaultSecurityFilterChain=DEBUG \
  --logging.level.org.springframework.security.web.FilterChainProxy=TRACE
# a preflight like the browser sends before a request with an Authorization header
curl -i -X OPTIONS localhost:8081/orders/2 -H "Origin: http://localhost:5173" \
  -H "Access-Control-Request-Method: GET" -H "Access-Control-Request-Headers: authorization"
```

The `DefaultSecurityFilterChain` log prints the filter list at startup; the `FilterChainProxy` log at TRACE level prints every filter each request goes through.
