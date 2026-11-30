# Tập 23: Unit test Spring Boot với Mockito và MockMvc

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 22 (`../22-specification-auditing/`, Spring Boot 4.1.2, Mockito 5.23). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 22

- `OrderServiceTest`: unit test thuần với Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `verify`, `ArgumentCaptor`, `doThrow`), không Spring, không database. 6 test cho `huyDon` và `datMon`.
- `OrderControllerWebTest`: test lát cắt `@WebMvcTest(OrderController.class)` với `@MockitoBean` cho service và `JwtDecoder`, `jwt()` của spring-security-test. 6 test: 401 có ProblemDetail, JSON từ service, 404, validation 400, tham số tìm kiếm gom vào `DonTimKiem`, ngày sai định dạng.
- `BaoMatConfig` tách làm ba: `BaoMatConfig` (chuỗi filter, CORS, đọc vai trò; thêm `@EnableConfigurationProperties(CorsProperties.class)`), `TokenConfig` (khóa, JwtEncoder, JwtDecoder, Clock), `DangNhapConfig` (PasswordEncoder, AuthenticationManager cần database). Test lát cắt chỉ import `BaoMatConfig`.
- `pom.xml`: nạp Mockito làm Java agent cho Surefire (`maven-dependency-plugin` goal `properties` + `argLine`), bỏ cảnh báo "self-attaching".
- Tổng 97 test.

## Chạy

```bash
# Chỉ unit test và test lát cắt: không cần Docker
mvn test -Dtest='OrderServiceTest,OrderControllerWebTest,DtoMapperTest'
# Toàn bộ (cần Docker cho Testcontainers)
mvn test        # 97 test
```
