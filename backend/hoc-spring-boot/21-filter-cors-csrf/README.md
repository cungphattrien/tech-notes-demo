# Tập 21: Filter chain, CORS và CSRF trong Spring Security

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 20 (`../20-refresh-token/`, Spring Boot 4.1.2, Spring Security 7.1.2). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 20

- `BaoMatConfig`: `.cors(...)` và bean `CorsConfigurationSource` (origin từ `moc.cors.allowed-origins`, method và header API dùng, expose `X-Request-Id` và `Location`, preflight nhớ 1 giờ); 401 và 403 sinh trong chuỗi filter đi qua `BaoMatLoiHandler`; comment giải thích vì sao CSRF tắt.
- `BaoMatLoiHandler`: AuthenticationEntryPoint và AccessDeniedHandler viết ProblemDetail (kèm `requestId`), vẫn giữ header `WWW-Authenticate` của chuẩn Bearer.
- `CorsProperties` (`moc.cors.*`); `application.yml` thêm `moc.cors.allowed-origins: http://localhost:5173`.
- Test: `FilterCorsCsrfTest` (7 test: danh sách filter, preflight, origin lạ, header trên response thật, 401 và 403 có ProblemDetail, POST không cần CSRF token).

Không có migration mới.

## Chạy

```bash
docker compose up -d
mvn test        # 75 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev \
  --logging.level.org.springframework.security.web.DefaultSecurityFilterChain=DEBUG \
  --logging.level.org.springframework.security.web.FilterChainProxy=TRACE
# preflight như trình duyệt gửi trước một request có header Authorization
curl -i -X OPTIONS localhost:8081/orders/2 -H "Origin: http://localhost:5173" \
  -H "Access-Control-Request-Method: GET" -H "Access-Control-Request-Headers: authorization"
```

Log `DefaultSecurityFilterChain` in danh sách filter lúc khởi động; log `FilterChainProxy` ở mức TRACE in từng filter mà mỗi request đi qua.
