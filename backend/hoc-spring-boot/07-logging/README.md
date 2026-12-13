# Episode 7: Logging in Spring Boot, SLF4J and Logback

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 6 (`../06-dispatcher-servlet/`, Spring Boot 4.1.2, Java 25, Logback 1.5.38, SLF4J 2.0.20). The Mộc shop data is sample data, see `../../DOMAIN.md`.

## Changes from episode 6

- `TimingFilter`: removed `println`, writes one INFO log line per request; puts the request id into the MDC and the `X-Request-Id` header.
- `RequestLogInterceptor`: only `preHandle` is left, writing the handler at DEBUG level.
- `DiscountService`: writes the discount calculation at DEBUG level.
- `application.yml`: `logging.pattern.correlation` puts the request id into every log line.
- `application-dev.yml`: DEBUG for `vn.moc.orderapi`, also writes to `logs/order-api.log`.
- `application-prod.yml`: libraries at WARN level, our own code stays at INFO.
- `practice/TryLog.java`: compares string concatenation with `{}`, and two ways to log an exception.
- `src/test/.../TimingFilterTest.java`: checks the log line and the request id with `OutputCaptureExtension`.

## Run

```bash
mvn test        # 6 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar
curl -i localhost:8080/menu/3

# dev: adds DEBUG lines and the file logs/order-api.log (port 8081)
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

# JSON logs (ECS format)
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --logging.structured.format.console=ecs

# the TryLog program (no Spring needed)
java -Dstdout.encoding=UTF-8 -Dloader.main=vn.moc.orderapi.practice.TryLog -cp target/order-api-0.0.1-SNAPSHOT.jar org.springframework.boot.loader.launch.PropertiesLauncher
```
