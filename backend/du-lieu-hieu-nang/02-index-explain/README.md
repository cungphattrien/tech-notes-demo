# Tập 2 (chặng 3): Index và EXPLAIN trên PostgreSQL

Series: Tối ưu backend: database, cache và hàng đợi (`toi-uu-backend`). Tập này độc lập, không cần chạy `order-api`.
Bảng `menu_items`, `orders`, `order_lines` giống tập 1. Khác ở dữ liệu: cùng 359 ngày bán (01/12/2025 đến 30/11/2026), nhưng mỗi
ngày nhiều đơn gấp 15 lần, tổng 2.090.085 đơn và 3.135.127 dòng món, để bảng đủ lớn mà thấy chênh lệch giữa có và không có chỉ mục.
Dữ liệu quán Mộc là minh họa, sinh bằng công thức (không dùng random).

## Chạy

```bash
docker compose up -d      # PostgreSQL 17 ở cổng 5441, nạp dữ liệu lần đầu mất khoảng một phút
# đợi log có dòng "ready to accept connections" lần thứ hai (lần đầu là máy chủ tạm lúc nạp dữ liệu)
docker logs moc-index-db 2>&1 | grep -c "ready to accept connections"

docker exec -i moc-index-db psql -U moc -d moc < thu/00-don-chi-muc.sql   # xóa chỉ mục cũ trước khi thử lại
docker exec -i moc-index-db psql -U moc -d moc < thu/01-khong-chi-muc.sql
bash chay-tat-ca.sh       # hoặc chạy cả 00 → 06 một lượt
```

Thứ tự các file trong `thu/`: 01 truy vấn khi chưa có chỉ mục, 02 tạo chỉ mục và đo lại, 03 hàm bọc cột (`created_at::date`),
04 cột ít giá trị (`status`), 05 chỉ mục ghép và thứ tự cột, 06 chi phí ghi của chỉ mục. Mỗi file tạo chỉ mục nó cần; chạy theo
đúng thứ tự (05 xóa chỉ mục của 03 và 04, rồi thay chỉ mục của 02 bằng chỉ mục ghép).

`ket-qua-mau.txt` là output của một lần chạy `chay-tat-ca.sh` trên máy đo (12 nhân, Docker Desktop, PostgreSQL 17.12).
Thời gian dao động vài chục phần trăm giữa các lần chạy; kế hoạch (loại node) mới là điều cần đọc.
Dọn: `docker compose down -v`.
