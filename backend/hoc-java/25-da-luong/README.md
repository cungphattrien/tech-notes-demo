# Tập 25: Đa luồng trong Java, race condition, synchronized và ExecutorService

Series: Học Java từ đầu cho người làm backend. Bài viết: xem trên blog Tech Notes, mục series `hoc-java-cho-backend`.

Đi từ tập 24 (`../24-java-time/`). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 24

- `SoDonTrongNgay`: mọi method public là `synchronized` (an toàn khi quầy và trang đặt món dùng chung).
- `TonKho`: số phần còn lại của món bán giới hạn; `layMot` kiểm và trừ trong một bước `synchronized`.
- `thunghiem/`: `ThuDemCong` (hai luồng cùng `++`), `ThuBanLo` (kiểm rồi trừ: bán lố khi không khóa), `ThuNhanCungLuc` (sổ đơn không khóa mất đơn), `ThuVolatile` và `ThuVolatileDung` (luồng không thấy cờ của luồng khác), `ThuPhaChe` (lần lượt, nhóm 4 luồng, virtual thread, quên tắt ExecutorService).
- Test: `DaLuongTest` (3 test, 8 luồng xuất phát cùng lúc). Tổng 133 test.

## Chạy

```bash
mvn test        # 133 test
mvn dependency:copy-dependencies
# Linux/macOS dùng ":" thay cho ";" trong classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuBanLo
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuPhaChe   # không tự kết thúc: Ctrl+C
```

Kết quả của các chương trình thử đa luồng khác nhau mỗi lần chạy và mỗi máy: đó chính là điều chúng muốn cho thấy.
