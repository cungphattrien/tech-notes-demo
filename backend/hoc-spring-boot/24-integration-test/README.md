# Tập 24: Integration test Spring Boot với Testcontainers

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 23 (`../23-unit-test/`, Spring Boot 4.1.2, Testcontainers, PostgreSQL 17). Dữ liệu quán Mộc là minh họa. Mã ứng dụng (`src/main`) không đổi; tập này chỉ sửa cách tổ chức test.

## Thay đổi so với tập 23

- `KiemThuTichHop`: lớp cha chung của mọi test tích hợp (`@SpringBootTest` với một bộ properties chung, `@AutoConfigureMockMvc`, `@Import` TestcontainersConfiguration và BeanThuNghiem). 21 class test kế thừa nó thay vì tự khai báo cấu hình.
- `BeanThuNghiem`: các bean thử nghiệm của `BayTransactionalTest` chuyển ra ngoài để không tách context riêng.
- `PersistenceContextTest`: bỏ property bật log SQL riêng (tách context); bật log khi cần bằng `-Dlogging.level.org.hibernate.SQL=DEBUG`.
- `DongMonTest`: tự tạo đơn qua `POST /orders` và xóa sau mỗi test, không sửa đơn của dữ liệu mẫu nữa.
- `TimDonTest`: không ghi cứng số 603, tính số đơn thật bằng câu đếm EXISTS.

Kết quả đo trên máy viết bài: trước 6 context, 5 container PostgreSQL, 44 giây; sau 2 context (một là `@WebMvcTest`), 1 container, khoảng 20–24 giây. 97 test.

## Chạy

```bash
mvn test                                                         # 97 test, cần Docker
mvn test -Dlogging.level.org.springframework.test.context.cache=DEBUG   # in thống kê cache context
mvn test -Dsurefire.runOrder=random                              # chạy các class theo thứ tự ngẫu nhiên
```
