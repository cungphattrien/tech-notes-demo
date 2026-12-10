# Tập 6 (chặng 3): Redis cơ bản cho người làm backend Java

Series: Tối ưu backend: database, cache và hàng đợi (`toi-uu-backend`). Tập này độc lập, không cần `order-api`. Redis 8.12.2 (image `redis:8`),
Spring Boot 4.1.2, Java 25. Dữ liệu quán Mộc là minh họa; số đo là số trên máy chạy demo (12 nhân, Docker Desktop), một máy duy nhất.

Hai phần: `thu/01-redis-cli.sh` gõ lệnh `redis-cli` cho các kiểu dữ liệu (string, TTL, hash, list, set, sorted set) và `src/` là app Spring Boot
dùng `StringRedisTemplate`: SET có thời gian sống, rồi 100 khách cùng mua 1 cái bánh khi kho có 10 cái, bằng hai cách (đọc rồi ghi, và `DECR`).

## Chạy

Chỉ cần Docker (Maven chạy trong container).

```bash
docker compose up -d redis              # Redis ở cổng 6380 trên máy bạn
bash thu/01-redis-cli.sh                # các kiểu dữ liệu; hoặc tự gõ: docker exec -it moc-redis redis-cli
docker compose run --rm thu             # app Java: TTL và 100 khách mua bánh (lần đầu mất vài phút để tải thư viện)
```

Trên Git Bash Windows đặt `MSYS_NO_PATHCONV=1` trước các lệnh `docker`. `ket-qua-mau.txt` là output của một lần chạy cả hai phần; thời gian
khác nhau giữa các lần, số "tồn cuối" của cách đọc rồi ghi cũng vậy. Dọn: `docker compose down -v`.
