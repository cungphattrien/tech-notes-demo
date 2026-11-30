# Tập 21: Lambda và Stream API trong Java, tính doanh thu đơn hàng

Series: Học Java từ đầu cho người làm backend. Bài viết: xem trên blog Tech Notes, mục series `hoc-java-cho-backend`.

Đi từ tập 20 (`../20-record-enum/`). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 20

- `OrderStatus.daThuTien()` (PAID hoặc DONE).
- `SoDonTrongNgay` viết lại bằng Stream: `donCua` (filter, toList), `khachTrongNgay` (toMap có hàm gộp), `demTheoTrangThai` (groupingBy vào EnumMap, trả `Map<OrderStatus, Long>`), `banChayNhat` và `comboPhoBien` (map). Method mới: `doanhThu()`, `thongKeDonDaThu()` (LongSummaryStatistics), `khachChiNhieuNhat()` trả `Optional<KhachChiTieu>`.
- Record `KhachChiTieu(khoaKhach, tongTien)`.
- `thunghiem/`: `ThuLambda` (anonymous class, lambda, method reference, Predicate), `ThuStreamLuoi` (stream lười, findFirst dừng sớm), `ThuBayStream` (dùng lại stream, toMap trùng khóa, toList không sửa được, parallel forEach vào ArrayList), `ThuDoanhThu` (báo cáo cuối ngày).
- `loi-bien-dich/BienTrongLambda.java`: sửa biến cục bộ trong lambda (cố ý không biên dịch được).
- Test: `DoanhThuTest` (5 test); `RecordEnumTest` đổi theo `Map<OrderStatus, Long>`.

## Chạy

```bash
mvn test        # 112 test
mvn dependency:copy-dependencies
# Linux/macOS dùng ":" thay cho ";" trong classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuDoanhThu
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuStreamLuoi
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuBayStream
```

Kết quả `parallel forEach` của `ThuBayStream` khác nhau mỗi lần chạy (thiếu phần tử hoặc ArrayIndexOutOfBoundsException): đó chính là điều nó muốn cho thấy.
