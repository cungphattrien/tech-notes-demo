# Tập 8 (chặng 4): GitHub Actions, tự test, build và đẩy image cho Spring Boot

Series: Deploy Spring Boot lên AWS bằng CI/CD (`deploy-spring-boot-aws`). Bản rút gọn của `order-api` (Spring Boot 4.1.2, Java 25) với quy tắc của quán Mộc (đơn từ 100.000 đồng được giảm 10%, `TinhTien.java`),
ba test JUnit và một test khởi động ứng dụng. Dữ liệu quán Mộc là minh họa.

- `.github/workflows/ci.yml`: workflow gồm job `test` (`mvn -B verify`) và job `image` (build và đẩy image lên GHCR, chỉ khi push vào `main` và job `test` đã xanh).
  GitHub chỉ chạy workflow nằm ở `.github/workflows/` của **gốc repo**; muốn dùng thật thì chép file này vào repo của bạn (và điều chỉnh `context` nếu ứng dụng không nằm ở gốc repo).
- `vi-du-loi/ci-sai.yml`: workflow cố ý viết sai để xem `actionlint` báo gì. Không dùng thật.
- `chay-demo.sh`: chạy trên máy bạn những gì workflow sẽ làm (actionlint, `mvn -B verify`, build image), bằng Docker.

## Chưa chạy được ở đây

Mình không chạy workflow trên GitHub thật (cần một repo trên GitHub), và chưa đẩy image lên GHCR (cần `GITHUB_TOKEN` của một lần chạy thật). `chay-demo.sh` chỉ chạy các lệnh tương đương và kiểm cú pháp bằng `actionlint`.
Phiên bản các action trong workflow (`actions/checkout` v7, `actions/setup-java` v6, `docker/setup-buildx-action` v4, `docker/login-action` v4, `docker/metadata-action` v6, `docker/build-push-action` v7) lấy từ trang release của từng action ngày 10/12/2026;
hãy kiểm tra lại khi bạn dùng.

## Chạy

```bash
bash chay-demo.sh        # cần Docker; lần đầu mất vài phút để tải thư viện. Trên Git Bash Windows script đã đặt MSYS_NO_PATHCONV=1
```

`ket-qua-mau.txt` là output của một lần chạy. Dọn: `docker rmi order-api:sha-<mã commit>` và `docker volume rm moc-m2-demo`.
