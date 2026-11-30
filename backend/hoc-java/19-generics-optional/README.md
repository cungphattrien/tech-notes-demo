# Tập 19: Generics và Optional trong Java

Series: Học Java từ đầu cho người làm backend. Bài viết: xem trên blog Tech Notes, mục series `hoc-java-cho-backend`.

Đi từ tập 18 (`../18-hashmap/`). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 18

- `BoDem<K>`: bộ đếm generic (`them`, `cua`, `tatCa`, `nhieuNhat`). `SoDonTrongNgay.soLuongTheoMon`, `demTheoCombo`, `banChayNhat` dùng nó.
- `SoDonTrongNgay.tim` trả `Optional<Order>`, `phaTiep` trả `Optional<Long>` (trước đây trả `null`).
- `thunghiem/`: `ThuRawType` (List không kiểu, ClassCastException lúc đọc), `ThuWildcard` (`? extends`, `? super`, type erasure), `ThuOptional` (map, orElse, orElseThrow và ba cái bẫy).
- `loi-bien-dich/`: hai file CỐ Ý không biên dịch được (Maven không đụng tới thư mục này), để xem lỗi của trình biên dịch.
- Test: `BoDemTest` (3 test); `SoDonTrongNgayTest` sửa theo Optional.

## Chạy

```bash
mvn test        # 94 test
mvn dependency:copy-dependencies
# Linux/macOS dùng ":" thay cho ";" trong classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuRawType     # cố ý kết thúc bằng ClassCastException
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuWildcard
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuOptional
cd loi-bien-dich && javac -encoding UTF-8 -cp ../target/classes -d ../target/loi SaiKieuPhanTu.java ListKhongBienThe.java
```
