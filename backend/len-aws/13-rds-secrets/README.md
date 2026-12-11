# Tập 13 (chặng 4): RDS và Secrets Manager, đưa mật khẩu database vào container an toàn

KHÔNG phải AWS thật. Hai phần:

1. `thu.sh` (moto + AWS CLI): MÔ PHỎNG RDS (DB instance riêng tư với `--manage-master-user-password`) và Secrets Manager (secret chứa thông tin nối database). Moto không tạo database thật, không xoay mật khẩu thật; trạng thái `available` là do moto trả lời.
2. `db` (PostgreSQL 17 trong Docker, THẬT) đóng vai database mà RDS sẽ cung cấp. Hai image nối vào nó: `Dockerfile.dung` lấy mật khẩu từ secret lúc khởi động (image không chứa mật khẩu), `Dockerfile.sai` ghi mật khẩu vào image bằng ARG/ENV để so sánh.

Trong `app-dung`, khóa AWS `thu` chỉ là đồ giả trỏ vào moto; trên AWS thật, quyền đọc secret đến từ IAM role của task hoặc instance, không có access key nào.

## Chạy

```
sh chay.sh        # cần docker; sinh mật khẩu ngẫu nhiên lúc chạy; tự dọn container và image khi xong
```

Kết quả mẫu: `ket-qua-mau.txt`.
