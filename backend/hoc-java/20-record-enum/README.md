# Tập 20: record, enum và bất biến trong Java

Series: Học Java từ đầu cho người làm backend. Bài viết: xem trên blog Tech Notes, mục series `hoc-java-cho-backend`.

Đi từ tập 19 (`../19-generics-optional/`). Dữ liệu quán Mộc là minh họa.

## Thay đổi so với tập 19

- `OrderStatus` (enum, tên theo `backend/DOMAIN.md`): `NEW`, `PAID`, `DONE`, `CANCELLED`, có `moTa()`, `tiepTheo()` (switch expression, `EnumSet`) và `coTheChuyenSang(...)`.
- `Order`: trường `status` (mặc định `NEW`), `getStatus()`, `chuyenSang(...)` kiểm luật chuyển trạng thái.
- Record `MonBanChay(ten, soLuong)` (compact constructor kiểm dữ liệu) thay cho `Map.Entry` trong `SoDonTrongNgay.banChayNhat`.
- Record `ComboBanChay(mon, soDon)` chép `Set.copyOf(mon)` khi tạo; `SoDonTrongNgay.comboPhoBien(n)`, `demTheoTrangThai()` (EnumMap).
- `thunghiem/`: `TrangThaiBangChuoi` (trạng thái là chuỗi: "done" và "DONE " vẫn hủy được), `ThuEnum`, `ThuRecord`, `MonBanChayKieuClass` (MonBanChay viết bằng class thường, 51 dòng, để so).
- `loi-bien-dich/`: `ThieuTrangThai` (switch thiếu CANCELLED), `SuaRecord` (gán vào trường của record). Maven không biên dịch thư mục này.
- Test: `RecordEnumTest` (13 test, gồm 8 ca chuyển trạng thái).

## Chạy

```bash
mvn test        # 107 test
mvn dependency:copy-dependencies
# Linux/macOS dùng ":" thay cho ";" trong classpath
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.TrangThaiBangChuoi
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuEnum
java -Dstdout.encoding=UTF-8 -cp "target/classes;target/dependency/*" vn.moc.donhang.thunghiem.ThuRecord
cd loi-bien-dich && javac -encoding UTF-8 -cp ../target/classes -d ../target/loi ThieuTrangThai.java SuaRecord.java
```
