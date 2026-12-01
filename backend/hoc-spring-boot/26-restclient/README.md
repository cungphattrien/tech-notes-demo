# Tập 26: Gọi API ngoài bằng RestClient, timeout và retry

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 25 (`../25-scheduled-async/`, Spring Boot 4.1.2, Spring Framework 7.0.10). Dữ liệu quán Mộc là minh họa. Dịch vụ giao hàng là chương trình giả lập (`gia-lap/GiaoHangGiaLap.java`), không phải dịch vụ thật nào.

## Thay đổi so với tập 25

- `pom.xml`: thêm `spring-boot-starter-restclient`.
- `giaohang/`: `GiaoHangProperties` (`moc.giao-hang.url`, `connect-timeout`, `read-timeout`), `GiaoHangConfig` (RestClient dùng `JdkClientHttpRequestFactory` có timeout, `@EnableResilientMethods`), `DichVuGiaoHang` (`@Retryable` thử lại tối đa 2 lần, chờ 300 ms rồi 600 ms, header `Idempotency-Key`), `ChuyenGiao`, `GiaoHangLoiException`, `GiaoHangController` (`POST /orders/{id}/giao-hang`, ghi nhật ký `GIAO_HANG`).
- `XuLyLoiToanCuc`: 502 cho dịch vụ giao hàng trả 5xx, 504 cho timeout hoặc mất kết nối.
- `gia-lap/GiaoHangGiaLap.java`: dịch vụ giả lập cổng 9090, chạy được bằng một lệnh `java`, chỉnh độ chậm, số lần 503 đầu, bật tắt hỗ trợ `Idempotency-Key`.
- Test: `DichVuGiaoHangTest` (5 test, `MockRestServiceServer`). Tổng 108 test.

## Chạy

```bash
docker compose up -d
mvn test        # 108 test
mvn package
# cửa sổ 1: dịch vụ giao hàng giả lập (chậm 3 giây, để thấy timeout 2 giây)
java gia-lap/GiaoHangGiaLap.java --cham-ms=3000
# cửa sổ 2: order-api
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
# cửa sổ 3 (giao-hang.json là UTF-8; truyền tiếng Việt thẳng bằng -d trên Windows dễ bị lỗi bảng mã)
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"thu-ngan","password":"moc-dev-123"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
curl -s -X POST localhost:8081/orders/3/giao-hang -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" -d @giao-hang.json
```

Tùy chọn của dịch vụ giả lập: `--cham-ms=N`, `--loi-dau=N` (N yêu cầu đầu trả 503), `--ho-tro-khoa=false`.
