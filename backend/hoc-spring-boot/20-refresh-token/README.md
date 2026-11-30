# Tập 20: Refresh token và phân quyền theo vai trò trong Spring Security

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 19 (`../19-security-jwt/`, Spring Boot 4.1.2, Spring Security 7.1.2). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 19

- Migration `V6__vai_tro_va_refresh_token.sql`: cột `users.role` (`NHAN_VIEN`, `QUAN_LY`), bảng `refresh_tokens` (mã băm SHA-256, `family`, `expires_at`, `used_at`, `revoked_at`). Dữ liệu mẫu `V6_1__quan_ly_mau.sql`: tài khoản `quan-ly`, mật khẩu `quan-ly-dev-456`.
- `VaiTro` (enum), `TaiKhoan.role`; `TokenService` thêm claim `roles`.
- `BaoMatConfig`: `@EnableMethodSecurity`; `POST/PUT/DELETE /menu` cần `ROLE_QUAN_LY`; `JwtAuthenticationConverter` đọc claim `roles` thành `ROLE_...` (thiếu nó, quản lý vẫn bị 403).
- `NhatKyService.cuaDon`: `@PreAuthorize("hasRole('QUAN_LY')")`.
- `XuLyLoiToanCuc`: `AccessDeniedException` trả 403 (thiếu nó, `@PreAuthorize` từ chối thành 500); `RefreshTokenKhongHopLeException` trả 401.
- `RefreshToken`, `RefreshTokenRepository` (`danhDauDaDung` chỉ cập nhật khi chưa dùng, `thuHoiCaHo`), `RefreshTokenService` (cấp, đổi có rotation, phát hiện dùng lại thì thu hồi cả family, đăng xuất).
- `AuthController`: `POST /auth/login` trả thêm `refreshToken`; `POST /auth/refresh`; `POST /auth/logout`.
- Test: `PhanQuyenTest` (5), `RefreshTokenTest` (5); các test sửa thực đơn hoặc xem nhật ký chạy với `@WithMockUser(roles = "QUAN_LY")`.

## Chạy

```bash
docker compose up -d
mvn test        # 68 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
curl -X POST localhost:8081/auth/login -H "Content-Type: application/json" -d '{"username":"quan-ly","password":"quan-ly-dev-456"}'
curl -X POST localhost:8081/auth/refresh -H "Content-Type: application/json" -d '{"refreshToken":"..."}'
```
