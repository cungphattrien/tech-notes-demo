# Tập 5 (chặng 4): Docker multi-stage và layered jar cho Spring Boot

Series: Deploy Spring Boot lên AWS bằng CI/CD (`deploy-spring-boot-aws`). Tiếp nối tập 4 (`../04-docker-spring-boot/`): cùng bản rút gọn của `order-api`
(Spring Boot 4.1.2, Java 25, chỉ Spring MVC) với `/health`, `/thong-tin`, `/don/{id}`. Dữ liệu quán Mộc là minh họa.

Ba Dockerfile, mỗi cái cải thiện một điều so với cái trước:

- `Dockerfile.1-hai-giai-doan`: hai giai đoạn. Giai đoạn `build` (Maven + JDK) dựng jar, giai đoạn chạy chỉ có JRE và jar. Image không còn mang Maven và JDK.
- `Dockerfile.2-cache-thu-vien`: chép `pom.xml` và tải thư viện (`mvn dependency:go-offline`) trước khi chép `src`, để lớp thư viện được cache khi chỉ code đổi.
- `Dockerfile.3-layered-jar`: tách jar thành các lớp bằng `java -Djarmode=tools -jar application.jar extract --layers`, rồi chép từng lớp vào image
  (thư viện ít đổi nằm dưới, code của bạn nằm trên cùng), và chạy bằng người dùng `moc` thay vì root.

## Chạy

```bash
docker build -f Dockerfile.3-layered-jar -t order-api:layered .
docker run -d --name order-api -p 8081:8080 order-api:layered
curl http://localhost:8081/health
docker stop order-api && docker rm order-api

bash chay-demo.sh       # chạy cả kịch bản: kích thước image, thời gian build lần đầu và sau khi sửa một dòng code (mất khoảng 10 phút)
```

Trên Git Bash Windows đặt `MSYS_NO_PATHCONV=1` (`chay-demo.sh` đã làm sẵn). `chay-demo.sh` xóa cache build của Docker (`docker builder prune -af`) và các image
`order-api` trước mỗi lần đo "lần đầu", và chép lại `ThongTinController.java` về nguyên bản ở cuối mỗi phép đo. `ket-qua-mau.txt` là output của một lần chạy trên máy đo
(12 nhân, Docker Desktop, mạng có sẵn); thời gian build, mã container và ngày giờ log khác nhau giữa các lần. Dọn: `docker rmi order-api:hai-giai-doan order-api:cache-thu-vien order-api:layered`
và `docker volume rm moc-m2-demo`.
