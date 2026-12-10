# Tập 10 (chặng 3): Gửi email bất đồng bộ, retry và dead letter queue

Ứng dụng Spring Boot 4.1.2 nhận đơn của quán Mộc và gửi email xác nhận theo hai cách: ngay trong request (chậm 2 giây vì máy chủ email giả lập chậm), hoặc bỏ việc vào hàng đợi RabbitMQ rồi trả lời ngay. Có retry trong consumer và dead letter queue cho tin hỏng hẳn. Máy chủ SMTP là Mailpit (giả, chỉ để thử).

## Chạy

```
docker compose up -d          # lần đầu mất vài phút vì Maven tải thư viện; đợi dòng "Started EmailApplication" trong `docker compose logs app`
sh kich-ban.sh                # cần curl; kết quả mẫu: ket-qua-mau.txt, nhật ký mẫu: nhat-ky-mau.txt
docker compose down -v
```

Giao diện: RabbitMQ http://localhost:15674 (guest/guest), Mailpit http://localhost:8026.

## Giới hạn

Địa chỉ chứa `loi` luôn lỗi, địa chỉ chứa `thu-lai` lỗi hai lần đầu: đó là giả lập trong `GuiEmail`, không phải lỗi SMTP thật. Chưa thử SMTP thật, chưa thử gửi trùng (idempotency), chưa thử đưa tin từ hàng đợi chết quay lại.
