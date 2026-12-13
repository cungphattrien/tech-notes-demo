# Episode 19: Spring Security and JWT, login for the order API

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 18 (`../18-proxy-aop/`, Spring Boot 4.1.2, Spring Security 7.1.2). The Mộc shop data is sample data.

## Changes from episode 18

- `pom.xml`: `spring-boot-starter-security`, `spring-boot-starter-security-oauth2-resource-server` (Spring Boot 3 called it `spring-boot-starter-oauth2-resource-server`), `spring-boot-starter-security-test`.
- Migration `V5__users.sql` (the `users` table); sample data `V5_1__sample_users.sql` (dev and test only): the account `cashier`, password `moc-dev-123`, stored as `{bcrypt}...`.
- Package `security/`: `Account`, `AccountRepository`, `AccountService` (UserDetailsService), `SecurityConfig` (SecurityFilterChain, PasswordEncoder, AuthenticationManager, JwtEncoder and JwtDecoder HS256, 5 second clock skew, issuer check), `TokenService`, `AuthController` (`POST /auth/login`), `JwtProperties` (`moc.jwt.*`).
- `GlobalExceptionHandler`: `AuthenticationException` returns 401 with the same sentence for a wrong password and for no such account.
- `TimingFilter`: `@Order(HIGHEST_PRECEDENCE)` so it runs before Spring Security (a 401 request still has a log line and X-Request-Id).
- Test: `SecurityTest` (7 tests, the real JWT flow); the old MockMvc tests gain `@WithMockUser`; `FlywayMigrationTest` adds versions 5 and 5.1.

## Run

```bash
docker compose up -d
mvn test        # 58 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
curl -i localhost:8081/orders/2                                   # 401
curl -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"cashier","password":"moc-dev-123"}'           # {"accessToken":"eyJ...","tokenType":"Bearer","expiresIn":900}
curl localhost:8081/orders/2 -H "Authorization: Bearer eyJ..."   # 200
```

The JWT signing key comes from the environment variable `JWT_SECRET`. The default value in `application.yml` is only for the dev machine and is already public; a real server must set its own key (`openssl rand -base64 32`).
