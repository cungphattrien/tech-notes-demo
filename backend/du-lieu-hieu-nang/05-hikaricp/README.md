# Tập 5 (chặng 3): Connection pool và HikariCP, cấu hình bao nhiêu kết nối là đủ

Series: Tối ưu backend: database, cache và hàng đợi (`toi-uu-backend`). Tập này nối tiếp tập 4 (`../04-khoa-lac-quan/`): ở đó 100 luồng chạy qua
pool mặc định 10 kết nối của Hikari. Tập này đo xem kích thước pool ảnh hưởng thế nào. Spring Boot 4.1.2, Java 25, PostgreSQL 17.
Dữ liệu quán Mộc là minh họa; số đo là số trên máy chạy demo (12 nhân, Docker Desktop), một máy duy nhất.

`PhongThiNghiem.java` chạy năm thí nghiệm: (1) cấu hình mặc định của pool do Spring Boot tạo, (2) 400 truy vấn từ 100 luồng với pool 1 đến 64 kết nối,
cho hai loại truy vấn (nặng CPU và chủ yếu là chờ), (3) pool hết kết nối và thông báo lỗi, (4) `leakDetectionThreshold` bắt kết nối giữ quá lâu,
(5) pool lớn hơn `max_connections` của PostgreSQL. Mỗi thí nghiệm tự tạo `HikariDataSource` riêng để đổi cấu hình; thí nghiệm 1 dùng pool do Spring Boot tạo.

## Chạy

Chỉ cần Docker (Maven chạy trong container).

```bash
docker compose up -d db        # PostgreSQL 17 ở cổng 5444
docker compose run --rm thu    # chạy cả năm thí nghiệm (lần đầu mất vài phút để tải thư viện)
```

Trên Git Bash Windows đặt `MSYS_NO_PATHCONV=1` trước các lệnh `docker`. `ket-qua-mau.txt` là output của một lần chạy; thời gian khác nhau giữa
các lần và giữa các máy. Dọn: `docker compose down -v`.
