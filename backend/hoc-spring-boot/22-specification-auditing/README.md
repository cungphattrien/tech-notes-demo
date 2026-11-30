# Tập 22: Specification, projection và auditing trong Spring Data JPA

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 21 (`../21-filter-cors-csrf/`, Spring Boot 4.1.2, Spring Data JPA 4.1.2, Hibernate 7.4). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 21

- `GET /orders` nhận thêm điều kiện tìm (đều không bắt buộc): `khach`, `trangThai` (nhiều giá trị), `tu`, `den` (ISO, khoảng nửa mở `[tu, den)`), `mon` (nhiều mã món, đơn có ít nhất một món), `nguoiTao`, `tongTu` (tổng tiền từ bao nhiêu, so bằng truy vấn con có sum). Gom trong record `DonTimKiem`.
- `DonSpecs`: mỗi điều kiện là một `Specification<Order>`, ghép bằng `Specification.allOf`; lọc theo món dùng `EXISTS` thay cho join (join làm lặp đơn, trang thiếu đơn, tổng sai). `OrderRepository` kế thừa thêm `JpaSpecificationExecutor<Order>`; bỏ `findByCustomerName`.
- `GET /orders/tom-tat`: cùng điều kiện, trả projection `DonTomTat` (5 cột, không có dòng món) qua `findBy(spec, q -> q.as(DonTomTat.class).page(pageable))`.
- Auditing: `AuditConfig` (`@EnableJpaAuditing`, `AuditorAware` lấy tên đăng nhập từ SecurityContext, bỏ qua anonymous), `Order` có `@CreatedDate`, `@CreatedBy`, `@LastModifiedDate`, `@LastModifiedBy`; `createdAt` không truyền vào constructor nữa. `Order.daDoi()` làm đơn "bẩn" khi chỉ dòng món đổi; `OrderService.dtoSauFlush` flush trước khi dựng DTO để response có người sửa đúng.
- Migration `V7__audit_don.sql`: `created_by`, `updated_at`, `updated_by` cho bảng `orders`.
- `OrderResponse` thêm `createdBy`, `updatedAt`, `updatedBy`.
- Test: `TimDonTest` (7 test: nhiều điều kiện, tổng tiền, tham số null trong JPQL lỗi trên PostgreSQL, join làm lặp đơn, gõ sai tên trường, bản tóm tắt 2 câu SQL, không điều kiện), `AuditingTest` (3 test); `PersistenceContextTest` đổi số câu UPDATE thành 2; `FlywayMigrationTest` thêm version 7. Tổng 85 test.

## Chạy

```bash
docker compose up -d
mvn test        # 85 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"thu-ngan","password":"moc-dev-123"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
# H%C3%B9ng là "Hùng" đã mã hóa URL (UTF-8)
curl -s "localhost:8081/orders?khach=H%C3%B9ng&trangThai=PAID&trangThai=DONE&tu=2026-11-10T00:00&den=2026-11-12T00:00&mon=1&mon=3&sort=id,asc&size=2" \
  -H "Authorization: Bearer $TOKEN"
curl -s "localhost:8081/orders/tom-tat?khach=H%C3%B9ng&trangThai=PAID&size=2" -H "Authorization: Bearer $TOKEN"
```
