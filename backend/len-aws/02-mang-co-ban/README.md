# Tập 2 (chặng 4): Mạng cơ bản cho backend, TCP/IP, DNS và HTTPS/TLS

Series: Deploy Spring Boot lên AWS bằng CI/CD (`deploy-spring-boot-aws`). Tập này độc lập, không cần `order-api`.
Hai container trong cùng một mạng Docker: `may-chu` (chạy `MayChuMoc.java`, bản tối thiểu chỉ có `/health`, ở cổng 8080 và 8081, lớp TLS bằng `socat` ở cổng 8443,
`iptables` chặn cổng 8081, cổng 8082 không ai lắng nghe) và `khach` (chỉ để gõ lệnh). Chứng chỉ do một CA riêng của demo cấp
(`Moc Demo CA`), tạo lúc `may-chu` khởi động và lưu trong volume `certs`; không có khóa hay chứng chỉ nào nằm trong repo.
Dữ liệu quán Mộc là minh họa; địa chỉ IP (192.168.0.x) do Docker cấp nên có thể khác trên máy bạn.

## Chạy

```bash
docker compose up -d --build       # dựng image (Ubuntu 26.04 + JDK 25 + công cụ mạng) và bật hai máy
# đợi vài giây đến khi `docker logs moc-may-chu` có dòng "Máy chủ Mộc chạy ở cổng 8081"
bash chay-demo.sh                  # chạy cả kịch bản: ip, dns, tcp, bắt tay 3 bước, thời gian từng bước, tls
docker compose exec khach bash     # hoặc vào máy khách tự gõ lệnh theo bài
```

`chay-demo.sh` chạy trên máy bạn và gọi `docker compose exec`; các lệnh của khách nằm ở `kich-ban/khach.sh`, phần tường lửa và chứng chỉ ở
`kich-ban/may-chu.sh`. `ket-qua-mau.txt` là output của một lần chạy (cổng nguồn trong phần tcpdump, thời hạn chứng chỉ và TTL của
`dig example.com` khác nhau mỗi lần; lệnh `dig example.com` cần máy bạn có mạng ra ngoài).
Dọn: `docker compose down -v`.
