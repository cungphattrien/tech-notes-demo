# Tập 12 (chặng 4): ECR, đẩy Docker image của Spring Boot lên AWS

KHÔNG phải AWS thật. Ba phần:

1. `thu.sh` (moto + AWS CLI): MÔ PHỎNG API ECR: tạo repository với tag bất biến và quét khi push, chính sách vòng đời, token đăng nhập, đẩy cùng một tag hai lần. Moto không lưu layer image thật; token do moto sinh không dùng được với ECR.
2. `day-image.sh`: đẩy và kéo image THẬT (order-api của `../04-docker-spring-boot`) qua registry cục bộ `localhost:5001` (Docker Distribution 3.1.4). Đây không phải ECR và registry này KHÔNG có tag bất biến, quét hay vòng đời.
3. `workflow/ecr.yml` và `trust-policy-github.json`: mẫu GitHub Actions đẩy image lên ECR bằng OIDC. `actionlint` 1.7.12 xác nhận cú pháp workflow đúng; workflow chưa chạy trên GitHub và chính sách tin cậy chưa tạo trên AWS (thay `<ACCOUNT_ID>`, `<ORG>`, `<REPO>`).

Cần jar `../04-docker-spring-boot/target/order-api-0.0.1-SNAPSHOT.jar` (build bằng `mvn package` ở thư mục đó).

## Chạy

```
docker compose up -d moto registry
docker compose --profile thu run --rm thu
sh day-image.sh
docker compose down -v
```

Kết quả mẫu: `ket-qua-mau.txt` (tag `sha-...` lấy từ commit hiện tại của repo demo nên mỗi lần một khác).
