# Tập 9 (chặng 3): RabbitMQ và Kafka, khi nào dùng cái nào

Một lab chạy được để thấy hai hệ thống hàng đợi khác nhau ở đâu, bằng client Java thuần (`amqp-client`, `kafka-clients`).

- RabbitMQ 4.4.1: hàng đợi việc (tin bị xóa sau khi ack), tin chưa ack được giao lại khi consumer chết, exchange fanout cho mỗi hàng đợi một bản sao.
- Kafka 4.3.1 (KRaft, một node): khóa quyết định phân vùng, hai nhóm consumer đọc độc lập, đọc lại từ đầu, hai consumer cùng nhóm chia phân vùng.

## Chạy

```
docker compose --profile thu run --rm thu
docker compose down -v
```

Lần đầu mất vài phút vì Maven tải thư viện. Kết quả mẫu nằm trong `ket-qua-mau.txt`.

## Giới hạn

Không đo throughput, chỉ một broker mỗi loại, không thử cluster, RabbitMQ Streams hay Spring AMQP/Spring Kafka.
Kafka 3 chỉ ổn định vì mã chờ cả hai consumer được gán phân vùng rồi mới gửi tin; nếu không, consumer vào trước có thể đọc hết.
