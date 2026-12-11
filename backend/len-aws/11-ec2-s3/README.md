# Tập 11 (chặng 4): EC2 và S3, chạy ứng dụng đầu tiên trên AWS

KHÔNG phải AWS thật. Hai phần:

1. `thu` (moto + AWS CLI): mô phỏng API của S3, IAM và EC2: bucket chứa bản build, role cho EC2 chỉ đọc bucket đó, instance profile, cặp khóa, security group và `run-instances` kèm user-data. Moto chỉ ghi nhận cấu hình, không tạo máy ảo và không chạy user-data.
2. `may-ao` (Ubuntu 26.04): chạy đúng file `user-data.sh` trong một container để kiểm tra các lệnh cài OpenJDK 25, tạo người dùng `moc` và chạy jar. Đây không phải EC2: không có systemd, không có instance profile, jar được chép từ thư mục chứ không tải từ S3.

Cần jar `order-api-0.0.1-SNAPSHOT.jar` của tập Docker (`../04-docker-spring-boot/target/`); chưa có thì build bằng `mvn package` trong thư mục đó, hoặc thay bằng bất kỳ jar Spring Boot nào có `/health`.

## Chạy

```
docker compose up -d moto
docker compose --profile thu run --rm thu
docker compose --profile may run --rm may-ao
docker compose down -v
```

Kết quả mẫu: `ket-qua-mau.txt` (ngày giờ trong dòng liệt kê S3 được thay bằng `<ngày giờ>`).
