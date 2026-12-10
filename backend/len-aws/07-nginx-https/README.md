# Tập 7 (chặng 4): Nginx reverse proxy và HTTPS cho Spring Boot

Series: Deploy Spring Boot lên AWS bằng CI/CD (`deploy-spring-boot-aws`). Bản rút gọn của `order-api` (Spring Boot 4.1.2, Java 25, chỉ Spring MVC) đứng sau nginx 1.30.9
(image `nginx:1.30`). Ứng dụng có `/health`, `/ai-goi` (cho biết giao thức và địa chỉ người gọi mà ứng dụng thấy) và `/cham?giay=N` (trả lời chậm N giây). Dữ liệu quán Mộc là minh họa.

## Chạy

Chỉ cần Docker. Chứng chỉ do `tao-chung-chi.sh` tạo (một CA riêng của demo và một chứng chỉ cho `localhost`, hiệu lực 30 ngày), nằm ở `chung-chi/` và không được commit.

```bash
bash tao-chung-chi.sh             # tạo chung-chi/ca.crt, server.crt, server.key
docker compose up -d --build      # nginx mở cổng 8080 (HTTP) và 8443 (HTTPS); ứng dụng không mở cổng nào ra máy bạn
curl --cacert chung-chi/ca.crt https://localhost:8443/health
FORWARD_HEADERS=framework docker compose up -d app   # cho ứng dụng tin các header X-Forwarded-*
bash chay-demo.sh                 # chạy cả kịch bản và in kết quả
```

Trên Git Bash Windows đặt `MSYS_NO_PATHCONV=1` (các script đã làm sẵn). `ket-qua-mau.txt` là output của một lần chạy; địa chỉ IP trong mạng Docker, giờ trong log và thời gian
khác nhau giữa các lần. Trình duyệt sẽ không tin CA của demo cho tới khi bạn thêm nó vào kho tin cậy; header HSTS của demo chỉ có `max-age=60`. Dọn: `docker compose down`
và xóa thư mục `chung-chi/`.
