# Tập 1 (chặng 3): CTE và window function cho báo cáo bán hàng

Series: Tối ưu backend: database, cache và hàng đợi (`toi-uu-backend`). Tập này độc lập, không cần chạy `order-api`.
Bảng `menu_items`, `orders`, `order_lines` giống `order-api` ở chặng 2. Dữ liệu quán Mộc là minh họa, sinh bằng công thức
(không dùng random): 139.339 đơn từ 01/12/2025 đến 30/11/2026, nghỉ Tết 16-20/02/2026 và nghỉ 04/11/2026.

## Chạy

```bash
docker compose up -d          # PostgreSQL 17 ở cổng 5440, tự nạp db/*.sql lần đầu (chờ vài giây)
docker exec -i moc-baocao-db psql -U moc -d moc < bao-cao/03-luy-ke-window.sql
```

Các file trong `bao-cao/` chạy theo thứ tự 01 → 11, mỗi file có một dòng chú thích đầu file. `06-top-mon-loi.sql` cố ý báo lỗi
`window functions are not allowed in WHERE`. `11-bao-cao-ca-nam.sql` bật `\timing`; thời gian là của máy đo (12 nhân, Docker Desktop). `12-luy-ke-ca-nam-hai-cach.sql` đo riêng cách tính lũy kế bằng truy vấn con và bằng window function trên 359 ngày có bán.
Dọn: `docker compose down -v`.
