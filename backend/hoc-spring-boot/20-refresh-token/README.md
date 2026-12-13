# Episode 20: Refresh tokens and role-based authorization in Spring Security

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 19 (`../19-security-jwt/`, Spring Boot 4.1.2, Spring Security 7.1.2). The Mộc shop data is sample data.

## Changes from episode 19

- Migration `V6__roles_and_refresh_tokens.sql`: the column `users.role` (`STAFF`, `MANAGER`), the table `refresh_tokens` (SHA-256 hash, `family`, `expires_at`, `used_at`, `revoked_at`). Sample data `V6_1__sample_manager.sql`: the account `manager`, password `quan-ly-dev-456`.
- `Role` (enum), `Account.role`; `TokenService` adds the `roles` claim.
- `SecurityConfig`: `@EnableMethodSecurity`; `POST/PUT/DELETE /menu` need `ROLE_MANAGER`; `JwtAuthenticationConverter` reads the `roles` claim into `ROLE_...` (without it a manager still gets 403).
- `EventLogService.ofOrder`: `@PreAuthorize("hasRole('MANAGER')")`.
- `GlobalExceptionHandler`: `AccessDeniedException` returns 403 (without it `@PreAuthorize` rejection becomes 500); `InvalidRefreshTokenException` returns 401.
- `RefreshToken`, `RefreshTokenRepository` (`markUsed` updates only when not yet used, `revokeFamily`), `RefreshTokenService` (issue, exchange with rotation, detect reuse and then revoke the whole family, logout).
- `AuthController`: `POST /auth/login` also returns `refreshToken`; `POST /auth/refresh`; `POST /auth/logout`.
- Test: `AuthorizationTest` (5), `RefreshTokenTest` (5); the tests that edit the menu or view the event log run with `@WithMockUser(roles = "MANAGER")`.

## Run

```bash
docker compose up -d
mvn test        # 68 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
curl -X POST localhost:8081/auth/login -H "Content-Type: application/json" -d '{"username":"manager","password":"quan-ly-dev-456"}'
curl -X POST localhost:8081/auth/refresh -H "Content-Type: application/json" -d '{"refreshToken":"..."}'
```
