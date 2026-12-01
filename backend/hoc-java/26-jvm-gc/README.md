# Tập 26: JVM, heap và garbage collection trong Java

Series: Học Java từ đầu cho người làm backend. Bài viết: xem trên blog Tech Notes, mục series `hoc-java-cho-backend`. Đây là tập cuối của chặng 1.

Đi từ tập 25 (`../25-da-luong/`). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 25

- `SoDonTrongNgay.chotNgay()`: trả về mọi đơn rồi xóa khỏi sổ; mã đơn tiếp tục tăng.
- `thunghiem/`: `ThuBoNho` (heap tối đa, bộ dọn rác), `ThuTranBoNho` (sổ không bao giờ xóa đơn: OutOfMemoryError với -Xmx64m), `ThuChotSo` (1.000.000 đơn với -Xmx64m nhờ chốt sổ), `ThuGiuBoNho` (giữ 200.000 đơn để xem bằng jcmd), `ThuDeQuy` (StackOverflowError).
- Test: `ChotSoTest` (2 test). Tổng 135 test.

## Chạy

```bash
mvn test        # 135 test
mvn dependency:copy-dependencies
# Linux/macOS dùng ":" thay cho ";" trong classpath
java -Xmx64m -Xlog:gc -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuTranBoNho
java -Xmx64m -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuChotSo
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuGiuBoNho
jcmd <PID> GC.class_histogram    # trong cửa sổ khác, khi ThuGiuBoNho đang chờ
```
