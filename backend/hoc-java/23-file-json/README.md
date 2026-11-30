# Tập 23: Đọc ghi file và JSON trong Java, NIO và Jackson

Series: Học Java từ đầu cho người làm backend. Bài viết: xem trên blog Tech Notes, mục series `hoc-java-cho-backend`.

Đi từ tập 22 (`../22-exception/`). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 22

- `pom.xml`: thêm Jackson 3 (`tools.jackson.core:jackson-databind:3.1.7`).
- `LuuDon`: lưu sổ đơn ra file JSON và đọc lại. Ghi an toàn: tạo thư mục nếu chưa có, ghi vào file tạm cùng thư mục rồi `Files.move(..., ATOMIC_MOVE)`. Đổi `Order` <-> `DonJson` bằng tay; dựng lại đơn qua Builder, `themMon`, `diToi`.
- Record `DonJson`, `DongJson` (hình dạng của file), `MonDaLuu` (record cài `CoTheBan`, giữ giá lúc đặt).
- `Order.diToi(OrderStatus)`: đi từ NEW tới trạng thái đích theo luật (chuyển từ `NhapDon` sang).
- `NhapDon`: bỏ ký tự BOM (U+FEFF) ở đầu file lưu từ Excel.
- `thunghiem/`: `ThuNio` (Path, ghi vào thư mục chưa có, createDirectories, Files.lines), `ThuBangMa` (windows-1258 đọc như UTF-8, BOM), `ThuJacksonThang` (đưa thẳng Order cho Jackson), `ThuLuuDon` (lưu và đọc lại ba đơn), `ThuGhiDoDang` (lỗi giữa lúc ghi: ghi thẳng và ghi qua file tạm), `ThuJsonLa` (thừa trường, enum sai, thiếu trường, sai cú pháp).
- Test: `LuuDonTest` (5 test), `NhapDonTest` thêm test BOM. Tổng 124 test.

## Chạy

Chạy trong thư mục này (các chương trình thử ghi vào `du-lieu/`).

```bash
mvn test        # 124 test
mvn dependency:copy-dependencies
# Linux/macOS dùng ":" thay cho ";" trong classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuLuuDon
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuGhiDoDang
```
