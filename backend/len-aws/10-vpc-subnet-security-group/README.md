# Tập 10 (chặng 4): VPC, subnet và security group

MÔ PHỎNG, không phải AWS thật. `motoserver/moto` giả API EC2 và `amazon/aws-cli` gọi vào đó để dựng cấu trúc mạng của `order-api`: VPC 10.0.0.0/16, một subnet public, hai subnet private, cổng internet, hai bảng định tuyến và ba security group nối nhau (internet -> ALB -> app -> database).

Moto kiểm tra CIDR (subnet nằm ngoài VPC hay chồng nhau thì bị từ chối) nhưng KHÔNG chuyển gói tin: nó không chứng minh một máy trong subnet private có ra được internet hay không, chỉ cho thấy cấu hình bạn tạo ra và cách đọc lại.

## Chạy

```
docker compose up -d moto
docker compose --profile thu run --rm thu
docker compose down -v
```

Kết quả mẫu: `ket-qua-mau.txt` (mã igw được thay bằng `igw-xxxx` vì moto sinh ngẫu nhiên).
