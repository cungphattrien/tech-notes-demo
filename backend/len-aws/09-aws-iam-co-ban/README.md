# Tập 9 (chặng 4): AWS cho người mới, mở tài khoản, cảnh báo chi phí và IAM

Đây là MÔ PHỎNG, không phải AWS thật. `motoserver/moto` giả API của AWS trên máy bạn, và `amazon/aws-cli` gọi vào đó. Folder chỉ minh họa nguyên tắc quyền tối thiểu của IAM: một người dùng chỉ được đọc một bucket S3, thử đọc (được), ghi (AccessDenied) và gọi IAM (AccessDenied).

Không có gì ở đây thay cho việc mở tài khoản AWS, bật MFA hay tạo AWS Budgets thật; các bước đó chỉ được mô tả trong bài.

## Chạy

```
docker compose up -d moto
docker compose --profile thu run --rm thu
docker compose down -v
```

Moto bỏ qua kiểm tra quyền cho `INITIAL_NO_AUTH_ACTION_COUNT` lệnh đầu (ở đây 5, đúng số lệnh chuẩn bị trong `thu.sh`), sau đó kiểm tra chữ ký và chính sách IAM. Nếu bạn thêm hay bớt lệnh chuẩn bị thì phải chỉnh số này. Kết quả mẫu nằm trong `ket-qua-mau.txt`.
