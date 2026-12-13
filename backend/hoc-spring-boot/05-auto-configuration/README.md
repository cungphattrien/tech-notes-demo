# Episode 5: Spring Boot auto-configuration, application.yml and profiles

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 4 (`../04-spring-ioc-di/`, Spring Boot 4.1.2, Java 25). The discount rule of the Mộc shop (sample data, see `../../DOMAIN.md`) now lives in configuration instead of being hardcoded.

## Changes from episode 4

- Removed `application.properties` and `PrintBeanList`; added `application.yml`, `application-dev.yml`, `application-prod.yml`.
- `MocProperties`: gathers the `moc.discount.*` settings into one typed object (`@ConfigurationProperties`).
- `DiscountService` and `DiscountController`: `GET /discount?total=...` returns the discount under the configured rule.
- `PrettyJsonConfig`: active only with the `pretty-json` profile, declares its own `JsonMapper` to show auto-configuration backing off.

## Requirements

JDK 17 or later (tried with Eclipse Temurin 25.0.5), Maven 3.9 or `./mvnw`.

## Run

```bash
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar
curl "http://localhost:8080/discount?tong=170000"

# the dev profile (port 8081, 15% off)
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

# an environment variable overrides the yml file (Linux/macOS/Git Bash)
MOC_GIAMGIA_PHANTRAM=20 java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.port=8082

# a command-line argument overrides everything
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --moc.discount.phan-tram=25

# see the auto-configuration report
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --debug

# pretty-printed JSON thanks to the self-declared JsonMapper bean
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=json-dep
```

The `prod` profile uses port 80, so it runs only when that port is free and you have permission.
