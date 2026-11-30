# Tập 19: Spring Security và JWT, đăng nhập cho API đơn hàng

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 18 (`../18-proxy-aop/`, Spring Boot 4.1.2, Spring Security 7.1.2). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 18

- `pom.xml`: `spring-boot-starter-security`, `spring-boot-starter-security-oauth2-resource-server` (Spring Boot 3 gọi là `spring-boot-starter-oauth2-resource-server`), `spring-boot-starter-security-test`.
- Migration `V5__nguoi_dung.sql` (bảng `users`); dữ liệu mẫu `V5_1__nguoi_dung_mau.sql` (chỉ dev và test): tài khoản `thu-ngan`, mật khẩu `moc-dev-123`, lưu dạng `{bcrypt}...`.
- Package `baomat/`: `TaiKhoan`, `TaiKhoanRepository`, `TaiKhoanService` (UserDetailsService), `BaoMatConfig` (SecurityFilterChain, PasswordEncoder, AuthenticationManager, JwtEncoder và JwtDecoder HS256, lệch đồng hồ 5 giây, kiểm issuer), `TokenService`, `AuthController` (`POST /auth/login`), `JwtProperties` (`moc.jwt.*`).
- `XuLyLoiToanCuc`: `AuthenticationException` trả 401 với cùng một câu cho sai mật khẩu và không có tài khoản.
- `ThoiGianFilter`: `@Order(HIGHEST_PRECEDENCE)` để chạy trước Spring Security (request 401 vẫn có log và X-Request-Id).
- Test: `BaoMatTest` (7 test, luồng JWT thật); các test MockMvc cũ thêm `@WithMockUser`; `FlywayMigrationTest` thêm phiên bản 5 và 5.1.

## Chạy

```bash
docker compose up -d
mvn test        # 58 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
curl -i localhost:8081/orders/2                                   # 401
curl -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"thu-ngan","password":"moc-dev-123"}'           # {"accessToken":"eyJ...","tokenType":"Bearer","expiresIn":900}
curl localhost:8081/orders/2 -H "Authorization: Bearer eyJ..."   # 200
```

Khóa ký JWT lấy từ biến môi trường `JWT_SECRET`. Giá trị mặc định trong `application.yml` chỉ dành cho máy dev và đã công khai; máy chủ thật phải đặt khóa riêng (`openssl rand -base64 32`).
