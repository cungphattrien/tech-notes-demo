# Tập 4 (chặng 4): Docker từ đầu, đóng gói app Spring Boot

Series: Deploy Spring Boot lên AWS bằng CI/CD (`deploy-spring-boot-aws`). Tập này độc lập, không cần `order-api` đầy đủ:
`src/` là bản rút gọn của `order-api` (Spring Boot 4.1.2, Java 25, chỉ có Spring MVC, không có database) với ba endpoint
`/health`, `/thong-tin` (tên quán đọc từ biến môi trường `MOC_TEN_QUAN`, mã máy, phiên bản Java) và `/don/{id}`. Dữ liệu quán Mộc là minh họa.

Hai cách viết Dockerfile để so sánh: `Dockerfile` chép jar đã build sẵn vào image `eclipse-temurin:25-jdk`;
`Dockerfile.build-trong-image` build jar ngay trong image (một giai đoạn, base `maven:3.9-eclipse-temurin-25`, kèm file
`Dockerfile.build-trong-image.dockerignore` để thư mục `target` của máy bạn không lọt vào).

## Chạy

```bash
# Build jar (Maven trong container, thư viện lưu ở volume moc-m2-demo), rồi build và chạy image:
docker run --rm -v "$PWD":/app -v moc-m2-demo:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn -q package -DskipTests
docker build -t order-api:1 .
docker run -d --name order-api -p 8081:8080 -e MOC_TEN_QUAN='Mộc Sài Gòn' order-api:1
curl http://localhost:8081/thong-tin
docker stop order-api && docker rm order-api

bash chay-demo.sh       # hoặc chạy cả kịch bản, kèm số đo thời gian và dung lượng
```

Trên Git Bash Windows đặt `MSYS_NO_PATHCONV=1` và dùng `$(pwd -W)` thay `$PWD` khi gắn volume (`chay-demo.sh` đã làm sẵn).
`ket-qua-mau.txt` là output của một lần chạy trên máy đo (12 nhân, Docker Desktop, mạng có sẵn); thời gian build, mã container và ngày giờ log
khác nhau giữa các lần chạy. `chay-demo.sh` xóa cache build của Docker (`docker builder prune -af`) và các image `order-api` trước khi chạy,
và chép lại `ThongTinController.java` về nguyên bản ở cuối. Dọn: `docker rmi order-api:1 order-api:2` và `docker volume rm moc-m2-demo`.
