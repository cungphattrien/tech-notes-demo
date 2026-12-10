# Tập 7 (chặng 3): Cache với @Cacheable, dữ liệu cũ và cache stampede

Series: Tối ưu backend: database, cache và hàng đợi (`toi-uu-backend`). Spring Boot 4.1.2, Java 25, PostgreSQL 17, Redis 8. Dữ liệu quán Mộc là minh họa:
cùng 2.090.085 đơn như tập 2 (`../02-index-explain/db/`), báo cáo "top 3 món theo tháng" là truy vấn thật trên dữ liệu đó. Số đo là số trên máy chạy demo
(12 nhân, Docker Desktop), một máy duy nhất.

`BaoCao.java` có truy vấn báo cáo và các cách đặt cache lên trên nó: `@Cacheable` thường, hết hạn nhanh (2 giây), `sync = true`, `sync = true` với cache manager có khóa,
làm mới trước khi hết hạn bằng `@CachePut`, `@CacheEvict`, và một lời gọi từ chính class (cache không chạy). `KichBan.java` chạy bốn thí nghiệm. `CauHinhCache.java` có hai
`RedisCacheManager`: mặc định (writer không khóa) và `cacheManagerKhoa` (`RedisCacheWriter.lockingRedisCacheWriter`).

## Chạy

Chỉ cần Docker (Maven chạy trong container). Lần đầu `db` mất khoảng một phút để nạp 2 triệu đơn; healthcheck dùng `pg_isready -h localhost` để chỉ báo
sẵn sàng khi PostgreSQL thật đã nghe qua TCP (không phải máy chủ tạm lúc khởi tạo).

```bash
docker compose up -d db redis
docker compose run --rm thu      # chạy cả bốn thí nghiệm; thí nghiệm 4 mất vài phút vì 100 truy vấn nặng chạy cùng lúc, nhiều lần
```

Trên Git Bash Windows đặt `MSYS_NO_PATHCONV=1` trước các lệnh `docker`. `ket-qua-mau.txt` là output của một lần chạy; thời gian khác nhau giữa các lần.
`compose.yaml` đặt `shm_size: 256mb` cho PostgreSQL: với mặc định 64 MB của Docker, 100 truy vấn song song báo lỗi
`could not resize shared memory segment ... No space left on device`. Dọn: `docker compose down -v`.
