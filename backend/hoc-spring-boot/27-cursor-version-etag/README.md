# Tập 27: Phân trang cursor, versioning và ETag

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 26 (`../26-restclient/`, Spring Boot 4.1.2, Spring Framework 7.0.10). Dữ liệu quán Mộc là minh họa. Ngày trong header `Deprecation` và `Sunset` cũng là ví dụ của demo.

## Thay đổi so với tập 26

- Phân trang theo con trỏ: `GET /orders/trang?kichCo=20&sau=<con trỏ>` (`ConTro`, `TrangDon`, hai query method mới trong `OrderRepository`, `OrderService.trangDon`).
- Versioning: header `API-Version` (`spring.mvc.apiversion` trong `application.yml`), phiên bản mặc định 1.0. `GET /orders/{id}` có hai phiên bản: 1.0 (`total` là số) và 2.0 (`total` là `{soTien, donVi}`, `OrderResponseV2`, `Tien`). `PhienBanApiConfig` thêm header `Deprecation`, `Sunset`, `Link` cho phiên bản 1.0.
- ETag cho `GET /orders/{id}`: tính từ `updated_at` (`OrderRepository.thoiDiemSua`), gửi `If-None-Match` thì nhận 304 khi đơn không đổi.
- CORS: cho phép header `API-Version` và `If-None-Match`, để JavaScript đọc được `ETag`.
- `phan-trang-lech.sh`: so sánh phân trang theo số trang với phân trang theo con trỏ khi có đơn mới chen vào.
- Test mới: `PhanTrangConTroTest`, `PhienBanApiTest`, `EtagTest`. Hai test cũ phải sửa: `SoCauSqlTest` (xem một đơn giờ là 2 câu SQL) và `OrderControllerWebTest` (service giả phải trả thời điểm sửa). Tổng 119 test.

## Chạy

```bash
docker compose up -d
mvn test        # 119 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.port=8081
# cửa sổ khác:
./phan-trang-lech.sh
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"username":"thu-ngan","password":"moc-dev-123"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
curl -s localhost:8081/orders/3 -H "Authorization: Bearer $TOKEN"                          # phiên bản 1.0
curl -s localhost:8081/orders/3 -H "Authorization: Bearer $TOKEN" -H "API-Version: 2.0"    # phiên bản 2.0
```
