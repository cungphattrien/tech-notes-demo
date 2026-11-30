# Tập 22: Exception trong Java, checked, unchecked và try-with-resources

Series: Học Java từ đầu cho người làm backend. Bài viết: xem trên blog Tech Notes, mục series `hoc-java-cho-backend`.

Đi từ tập 21 (`../21-lambda-stream/`). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 21

- `NhapDon`: nhập file đơn cuối ca (`tên khách;mã:số lượng,...;trạng thái`), mỗi dòng một đơn. Dòng sai thành `DongLoi` (số dòng, nội dung, lý do), các dòng đúng vẫn được nhập. `nhapFile(Path)` dùng try-with-resources và khai báo `throws IOException`.
- `DongDonLoiException`: checked exception có số dòng, nội dung và cause (exception gốc).
- Record `DongLoi` và `KetQuaNhap`.
- `du-lieu/ca-sang.txt`: file mẫu 9 đơn, 6 dòng cố ý sai.
- `thunghiem/`: `ThuNhapBangStream` (một dòng sai làm cả stream dừng), `ThuNuotLoi` (catch Exception rồi bỏ qua, nuốt cả lỗi lập trình), `ThuDongTaiNguyen` (không đóng, finally làm mất lỗi gốc, try-with-resources và suppressed), `ThuNhapCa` (nhập file mẫu, file thiếu, stack trace có Caused by).
- `loi-bien-dich/`: `LambdaNemIOException`, `ThuTuCatch`, `MultiCatchChaCon` (cố ý không biên dịch được).
- Test: `NhapDonTest` (6 test).

## Chạy

Chạy các lệnh trong thư mục này (file mẫu đọc theo đường dẫn tương đối `du-lieu/ca-sang.txt`).

```bash
mvn test        # 118 test
mvn dependency:copy-dependencies
# Linux/macOS dùng ":" thay cho ";" trong classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuNhapCa
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuDongTaiNguyen
javac -d /tmp/lbd loi-bien-dich/ThuTuCatch.java   # xem lỗi biên dịch
```
