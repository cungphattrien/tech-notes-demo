# Tập 1 (chặng 4): Linux và terminal cơ bản cho người làm backend

Series: Deploy Spring Boot lên AWS bằng CI/CD (`deploy-spring-boot-aws`). Tập này độc lập, không cần `order-api`.
`ung-dung/MayChuMoc.java` là máy chủ HTTP nhỏ (chỉ dùng JDK) đóng vai `order-api` để thử lệnh Linux: `/health`, `/don/{id}`
(đơn 13 cố ý lỗi), đọc cổng từ biến `PORT`, in log khi nhận tín hiệu tắt. Dữ liệu quán Mộc là minh họa.

## Chạy

```bash
docker build -t moc-linux .                 # Ubuntu 26.04 + JDK 25 (Temurin 25.0.5), người dùng thường tên moc
docker run --rm -it moc-linux               # vào shell, tự gõ lệnh theo bài
# hoặc chạy cả kịch bản và xem kết quả (trên Git Bash Windows thêm MSYS_NO_PATHCONV=1 và dùng đường dẫn Windows cho -v):
docker run --rm -v "$PWD/chay-demo.sh:/home/moc/chay-demo.sh:ro" moc-linux bash /home/moc/chay-demo.sh
```

`ket-qua-mau.txt` là output của một lần chạy `chay-demo.sh` (giờ trong log khác nhau mỗi lần chạy, PID có thể khác).
