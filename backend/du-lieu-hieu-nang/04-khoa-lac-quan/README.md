# Tập 4 (chặng 3): Khóa lạc quan và khóa bi quan, sửa lỗi bán lố món cuối cùng

Series: Tối ưu backend: database, cache và hàng đợi (`toi-uu-backend`). Đây là bước đầu của dự án `flash-sale` (bán số lượng có hạn
khi nhiều người đặt cùng lúc), tách riêng khỏi `order-api`. Spring Boot 4.1.2, Java 25, PostgreSQL 17.
Dữ liệu quán Mộc là minh họa; số đo là số trên máy chạy demo (12 nhân, Docker Desktop), một máy duy nhất.

Tiếp nối tập 3 (`../03-transaction-mvcc/`): hai khách cùng mua cái bánh cuối cùng thì database bán lố. Tập này đưa kịch bản đó vào
Spring Data JPA và thử bốn cách bán: không khóa, khóa bi quan (`PESSIMISTIC_WRITE`), khóa lạc quan (`@Version` kèm thử lại), và một câu
`UPDATE` có điều kiện. Mỗi kịch bản cho 100 khách (100 luồng) cùng mua 1 cái bánh khi kho còn 10 (hoặc 100) cái.

## Chạy

Chỉ cần Docker, không cần cài Java hay Maven (Maven chạy trong container, thư viện tải về lưu ở volume `m2`).

```bash
docker compose up -d db                 # PostgreSQL 17 ở cổng 5443
docker compose run --rm thu             # 100 khách, hai kịch bản (10 bánh và 100 bánh), mỗi kịch bản 3 vòng (lần đầu mất vài phút để tải thư viện)
docker compose run --rm thu mvn -q spring-boot:run -Dspring-boot.run.profiles=sql   # một khách, in câu SQL của từng cách
```

Trên Git Bash Windows đặt `MSYS_NO_PATHCONV=1` trước các lệnh `docker`. Mã nguồn ở `src/main/java/vn/moc/flashsale/`: `BanHang.java` có bốn cách bán,
`KichBan.java` chạy 100 luồng, `MotKhach.java` in SQL. Bảng do Flyway tạo (`V1__ton_kho_va_don_hang.sql`).
`ket-qua-mau.txt` là output của một lần chạy; thời gian và số lần thử lại khác nhau giữa các lần, số bán lố của cách 1 cũng vậy.
Dọn: `docker compose down -v`.
