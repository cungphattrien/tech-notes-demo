# Tập 24: java.time, ngày giờ đơn hàng và múi giờ

Series: Học Java từ đầu cho người làm backend. Bài viết: xem trên blog Tech Notes, mục series `hoc-java-cho-backend`.

Đi từ tập 23 (`../23-file-json/`). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 23

- `Order`: thêm `datLuc` (Instant) và `ghiGioDat(Instant)` (ghi một lần).
- `SoDonTrongNgay`: nhận `Clock` (constructor mới), ghi giờ đặt khi `nhan`; thêm `doanhThuTheoNgay(ZoneId)` và `donChoQua(Duration)`.
- `GiamGioVang`: tính giờ vàng theo múi giờ của quán (`GIO_QUAN = Asia/Ho_Chi_Minh`), constructor mới nhận `ZoneId`; constructor cũ giữ lại (lấy múi giờ của đồng hồ, sai khi máy chủ chạy UTC).
- `DonJson` thêm `datLuc`; `LuuDon` lưu và đọc lại giờ đặt (Jackson 3 ghi Instant thành chuỗi ISO-8601).
- `thunghiem/`: `ThuDateCu` (Date, Calendar), `ThuCungMotLuc` (Instant, ZonedDateTime, LocalDateTime trên hai máy), `ThuGioVang`, `ThuDoanhThuTheoNgay`, `ThuDinhDang` (yyyy và YYYY, 31/02, STRICT), `ThuThoiLuong` (Duration, Period, giờ mùa hè), `ThuLuuGioDat`.
- Test: `ThoiGianTest` (6 test). Tổng 130 test.

## Chạy

```bash
mvn test        # 130 test
mvn dependency:copy-dependencies
# Linux/macOS dùng ":" thay cho ";" trong classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuGioVang
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuDoanhThuTheoNgay
```
