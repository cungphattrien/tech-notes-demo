#!/usr/bin/env bash
# Mô phỏng một nhóm hai người (An và Bình) trên một repo gốc (origin.git). Không cần GitHub: origin là một thư mục.
# Mỗi lệnh in ra với dấu $ rồi tới output thật.
export GIT_EDITOR=true
git config --global init.defaultBranch main
git config --global advice.detachedHead false
git config --global advice.skippedCherryPicks false

chay() { echo "\$ $*"; eval "$@" 2>&1; echo; }
nhan() { echo; echo "################ $*"; }

rm -rf ~/lam-viec; mkdir ~/lam-viec; cd ~/lam-viec

nhan "0. Chuẩn bị: repo gốc và bản sao của An"
chay "git --version"
git init -q --bare origin.git
git clone -q origin.git an 2>/dev/null; cd an
git config user.name "An"; git config user.email "an@example.com"
mkdir src
printf '# order-api\n\nTính tiền đơn của quán Mộc.\n' > README.md
cat > src/DonHang.java <<'EOF'
public class DonHang {

    static long tinhTien(long giaMon, int soLuong) {
        return giaMon * soLuong;
    }
}
EOF
git add . && git commit -q -m "Khởi tạo: tính tiền đơn" && git push -q origin main 2>&1
cd ..
git clone -q origin.git binh 2>/dev/null
git -C binh config user.name "Bình"; git -C binh config user.email "binh@example.com"

nhan "1. Bình làm tính năng phí giao hàng trên nhánh riêng và đẩy lên"
cd binh
chay "git switch -c feat/phi-giao-hang"
cat > src/DonHang.java <<'EOF'
public class DonHang {

    static long tinhTien(long giaMon, int soLuong, long phiGiao) {
        return giaMon * soLuong + phiGiao;
    }
}
EOF
git commit -q -am "Thêm phí giao hàng vào tính tiền"
chay "git push -q -u origin feat/phi-giao-hang"
cd ..

nhan "2. An làm tính năng giảm giá, hai commit, cũng trên nhánh riêng"
cd an
chay "git switch -c feat/giam-gia"
cat > src/DonHang.java <<'EOF'
public class DonHang {

    static long tinhTien(long giaMon, int soLuong, int phanTramGiam) {
        return giaMon * soLuong * (100 - phanTramGiam) / 100;
    }
}
EOF
git commit -q -am "Thêm tham số phần trăm giảm giá"
printf 'Giảm giá: tham số phanTramGiam từ 0 đến 100.\n' >> README.md
git commit -q -am "Ghi chú cách dùng giảm giá vào README"
chay "git push -q -u origin feat/giam-gia"
chay "git log --oneline --graph --all"
cd ..

nhan "3. Pull request của Bình được merge trước (mô phỏng nút Merge trên GitHub bằng một bản sao thứ ba)"
git clone -q origin.git github 2>/dev/null; cd github
git config user.name "GitHub"; git config user.email "noreply@example.com"
git merge -q --no-ff origin/feat/phi-giao-hang -m "Merge pull request #1 from binh/feat/phi-giao-hang"
git push -q origin main 2>&1
cd ..

nhan "4. An cập nhật nhánh của mình theo main. Cách 1: merge main vào nhánh"
cd an
chay "git fetch -q origin"
chay "git switch -c giam-gia-merge feat/giam-gia"
chay "git merge origin/main || true"
chay "cat src/DonHang.java"
cat > src/DonHang.java <<'EOF'
public class DonHang {

    static long tinhTien(long giaMon, int soLuong, int phanTramGiam, long phiGiao) {
        return giaMon * soLuong * (100 - phanTramGiam) / 100 + phiGiao;
    }
}
EOF
chay "git add src/DonHang.java && git commit -q --no-edit"
chay "git log --oneline --graph"

nhan "5. Cách 2: rebase nhánh lên main (làm lại từ nhánh feat/giam-gia ban đầu)"
chay "git switch feat/giam-gia"
chay "git rebase origin/main || true"
cat > src/DonHang.java <<'EOF'
public class DonHang {

    static long tinhTien(long giaMon, int soLuong, int phanTramGiam, long phiGiao) {
        return giaMon * soLuong * (100 - phanTramGiam) / 100 + phiGiao;
    }
}
EOF
chay "git add src/DonHang.java && git rebase --continue"
chay "git log --oneline --graph"

nhan "6. Sau rebase, lịch sử nhánh đã đổi nên push thường bị từ chối"
chay "git push origin feat/giam-gia || true"
chay "git push --force-with-lease origin feat/giam-gia"

nhan "7. Squash: gom cả nhánh thành một commit trên main (nút Squash and merge làm việc này phía GitHub)"
chay "git switch -c giam-gia-squash origin/main"
chay "git merge --squash feat/giam-gia"
chay "git commit -q -m 'Thêm giảm giá cho đơn hàng (#2)'"
chay "git log --oneline --graph"
cd ..

nhan "8. --force-with-lease bảo vệ commit của người khác"
cd binh
chay "git fetch -q origin && git switch -c review origin/feat/giam-gia"
printf '// Bình nhận xét: nên kiểm tra phanTramGiam trong khoảng 0 đến 100\n' >> src/DonHang.java
git commit -q -am "Bình thêm ghi chú review"
chay "git push -q origin review:feat/giam-gia"
cd ../an
chay "git switch feat/giam-gia"
chay "git commit -q --amend -m 'Ghi chú cách dùng giảm giá vào README (sửa câu chữ)'"
chay "git push --force-with-lease origin feat/giam-gia || true"
