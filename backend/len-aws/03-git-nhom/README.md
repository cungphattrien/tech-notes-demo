# Tập 3 (chặng 4): Git flow, rebase và pull request cho dự án làm theo nhóm

Series: Deploy Spring Boot lên AWS bằng CI/CD (`deploy-spring-boot-aws`). Tập này độc lập, không cần `order-api`.
`kich-ban.sh` mô phỏng một nhóm hai người (An và Bình) trên repo gốc `origin.git` (chỉ là một thư mục, không cần GitHub):
hai nhánh tính năng sửa cùng một hàm `tinhTien`, merge và rebase để cập nhật nhánh theo `main`, squash, và
`--force-with-lease` bảo vệ commit của người khác. Nút "Merge" của GitHub được mô phỏng bằng một bản sao thứ ba. Dữ liệu quán Mộc là minh họa.

## Chạy

```bash
docker build -t moc-git .      # Ubuntu 26.04 + JDK 25 + Git, người dùng thường tên moc
docker run --rm moc-git        # chạy cả kịch bản và in output
docker run --rm -it moc-git bash   # hoặc vào shell, mở kich-ban.sh ra gõ từng lệnh
```

`ket-qua-mau.txt` là output của một lần chạy; mã băm commit (7 ký tự đầu mỗi dòng của `git log`) khác nhau mỗi lần chạy vì
có ngày giờ commit. Các phần của GitHub (nút Squash and merge, Rebase and merge, branch protection) không chạy được ở đây, bài chỉ dẫn lại tài liệu.
