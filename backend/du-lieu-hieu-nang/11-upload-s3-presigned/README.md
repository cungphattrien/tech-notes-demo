# Tập 11 (chặng 3): Upload file lên S3 bằng presigned URL

Ứng dụng Spring Boot 4.1.2 (AWS SDK for Java v2 2.46.7) không nhận file. Nó cấp URL ký sẵn (presigned URL) để khách tải ảnh thẳng lên kho file, và URL ký sẵn khác để xem ảnh trong thời gian ngắn.

LƯU Ý: kho file ở đây là SeaweedFS (tương thích API S3), KHÔNG phải AWS S3 thật. Cách tính chữ ký giống S3 nên mã Java không đổi, nhưng thông báo lỗi, giới hạn và hành vi chi tiết có thể khác S3 thật.

## Chạy

```
docker compose up -d      # lần đầu tải image SeaweedFS (~1 GB) và thư viện Maven; đợi dòng "Started UploadApplication" trong `docker compose logs app`
sh kich-ban.sh            # cần curl; kết quả mẫu: ket-qua-mau.txt
docker compose down -v
```

Khóa trong `compose.yaml` và `s3-seaweed.json` chỉ dùng cho thử nghiệm cục bộ.
