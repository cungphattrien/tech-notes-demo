# Tập 8 (chặng 3): Rate limiting bằng Redis trong Spring Boot

Series: Tối ưu backend: database, cache và hàng đợi (`toi-uu-backend`). Spring Boot 4.1.2, Java 25, Redis 8. Dữ liệu quán Mộc là minh họa;
số đo là số trên máy chạy demo (12 nhân, Docker Desktop), một máy duy nhất.

Ba cách giới hạn tốc độ, cùng giao diện `GioiHan.thu(khoa)`: `DocRoiGhiSai` (đọc rồi tăng, cách sai), `CuaSoCoDinh` (`INCR` kèm `EXPIRE`, chia thời gian thành các khúc đều nhau),
và `CuaSoTruot` (sorted set kèm script Lua `src/main/resources/scripts/cua-so-truot.lua`, đếm trong khoảng thời gian gần nhất tính lùi từ bây giờ).
`GioiHanInterceptor` đặt cửa sổ trượt trước mọi đường dẫn `/api/**`: quá giới hạn thì trả `429` kèm `Retry-After`; Redis không trả lời thì cho qua (mở cửa).

## Chạy

Chỉ cần Docker (Maven chạy trong container).

```bash
docker compose up -d redis
docker compose run --rm thu     # ba thí nghiệm thuật toán (race, ranh giới khúc, thời gian mỗi lần hỏi); lần đầu mất vài phút để tải thư viện
bash chay-http.sh               # chạy API ở cổng 8082, gọi bằng curl: 429, Retry-After, khóa khác nhau, Redis ngừng trả lời
```

Trên Git Bash Windows đặt `MSYS_NO_PATHCONV=1` (script đã làm sẵn). `ket-qua-mau.txt` là output của một lần chạy cả hai phần; số request "được qua" của cách đọc rồi tăng khác nhau giữa các lần
(trong một lần chạy khác mình thấy 27 và 12 thay vì 100 và 97). Lưu ý khi nạp script Lua: dùng `new DefaultRedisScript<>(chuỗi, List.class)`; nếu dùng `setLocation(...)` thì Spring kiểm tra thời gian sửa file ở mỗi lần gọi,
và với thư mục dự án gắn từ Windows vào Docker, mỗi lần gọi mất khoảng 11,6 ms thay vì khoảng 0,3 ms. Dọn: `docker compose down -v`.
