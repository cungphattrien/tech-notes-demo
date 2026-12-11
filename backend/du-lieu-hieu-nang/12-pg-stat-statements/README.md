# Tập 12 (chặng 3): pg_stat_statements, tìm truy vấn chậm và sửa bằng index

PostgreSQL 17.12 có bật `pg_stat_statements`, bảng `orders` 1.000.000 dòng (dữ liệu sinh bằng công thức, không dùng random). `kich-ban.sh` dùng `pgbench` chạy tải 20 giây với bốn loại truy vấn, xem `pg_stat_statements` để tìm truy vấn tốn nhiều thời gian nhất, đọc `EXPLAIN (ANALYZE, BUFFERS)`, thêm hai index rồi đo lại.

## Chạy

```
docker compose up -d      # đợi khoảng 1 phút để nạp 1 triệu dòng
sh kich-ban.sh            # cần docker; kết quả mẫu: ket-qua-mau.txt
docker compose down -v
```

## Giới hạn

Chạy trên một máy (Docker trên Windows), một database, 4 kết nối, dữ liệu nằm hết trong bộ nhớ đệm (`shared hit`), không có ghi đồng thời. Số đo thay đổi theo máy; hình dạng kết quả (truy vấn nào đứng đầu, trước và sau index) mới là điều cần xem.
