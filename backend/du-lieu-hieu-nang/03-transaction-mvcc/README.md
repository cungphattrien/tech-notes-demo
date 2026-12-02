# Tập 3 (chặng 3): Transaction, isolation level và MVCC trên PostgreSQL

Series: Tối ưu backend: database, cache và hàng đợi (`toi-uu-backend`). Tập này độc lập, không cần `order-api`.
Hai bảng nhỏ để nhìn rõ từng dòng: `ton_kho` (còn đúng 1 cái bánh flan) và `don_hang`. Dữ liệu quán Mộc là minh họa.

## Chạy

```bash
docker compose up -d        # PostgreSQL 17 ở cổng 5442, tự nạp db/*.sql lần đầu
# đợi log có dòng "ready to accept connections" lần thứ hai
docker logs moc-giaodich-db 2>&1 | grep -c "ready to accept connections"
bash chay-tat-ca.sh         # chạy cả 01 → 07 (trên Git Bash Windows đặt MSYS_NO_PATHCONV=1 trước)
```

Kịch bản một phiên là `thu/NN-ten.sql` (01, 02). Kịch bản hai phiên là cặp `thu/NN-ten.a.sql` và `thu/NN-ten.b.sql` (03 đến 07):
`chay-tat-ca.sh` chạy hai file song song, đặt nhãn `[A]`/`[B]` cho từng dòng output, và `pg_sleep` trong file canh thứ tự các bước.
Muốn tự làm, mở hai cửa sổ `docker exec -it moc-giaodich-db psql -U moc -d moc` rồi gõ từng bước theo đúng thứ tự trong file.
`thu/00-dat-lai.sql` đưa dữ liệu về lúc đầu và được chạy trước mỗi kịch bản. `ket-qua-mau.txt` là output của một lần chạy
(mã transaction và ctid trong kịch bản 02 khác nhau mỗi lần). Dọn: `docker compose down -v`.
