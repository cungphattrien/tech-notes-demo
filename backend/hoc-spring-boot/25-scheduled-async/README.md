# Tập 25: @Scheduled và @Async trong Spring Boot

Series: Học Spring Boot: xây API đặt hàng từ con số 0. Bài viết: xem trên blog Tech Notes, mục series `hoc-spring-boot`.

Tiếp tục `order-api` của tập 24 (`../24-integration-test/`, Spring Boot 4.1.2). Dữ liệu quán Mộc là minh họa. Email là giả lập (không gửi thật).

## Thay đổi so với tập 24

- `lich/LichConfig`: `@EnableScheduling`, tắt được bằng `moc.lich.bat=false`.
- `lich/NhacDonJob`: mỗi phút (`fixedDelay`), nhắc đơn mới chờ quá 15 phút (ghi nhật ký `NHAC_CHO`, log WARN), mỗi đơn một lần.
- `lich/DonDepTokenJob`: 3 giờ sáng giờ Việt Nam (`cron` + `zone`), xóa refresh token hết hạn bằng một câu DELETE.
- `AsyncConfig`: `@EnableAsync`.
- `email/EmailXacNhan` (giả lập, chậm 2 giây), `email/DonDaDat` (sự kiện), `email/GuiEmailKhiDatDon` (`@Async` + `@TransactionalEventListener(AFTER_COMMIT)`). `OrderService.datMon` phát sự kiện thay vì gọi email.
- Repository: `OrderRepository.findByStatusAndCreatedAtBetween`, `OrderEventRepository.existsByOrderIdAndType`, `RefreshTokenRepository.xoaHetHanTruoc`.
- `application.yml`: `moc.lich.bat`, `moc.nhac-don.*`, `moc.don-token.cron`, `moc.email.do-tre`.
- Test: `ViecNenTest` (6 test, Awaitility cho @Async), `OrderServiceTest` kiểm sự kiện, `KiemThuTichHop` tắt lịch và bỏ độ trễ email. Tổng 103 test.

## Chạy

```bash
docker compose up -d
mvn test        # 103 test
mvn package
# chu kỳ nhắc đơn 5 giây để thấy nhanh
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --moc.nhac-don.chu-ky=5s
```
