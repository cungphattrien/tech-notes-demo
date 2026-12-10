#!/usr/bin/env bash
# Chạy trên máy bạn (cần Docker) những gì workflow sẽ làm trên GitHub: kiểm cú pháp workflow bằng actionlint,
# chạy `mvn -B verify` như job "test", rồi build image như job "image" (không đẩy lên registry). Mỗi lệnh in với dấu $ rồi tới output thật.
# CHƯA chạy được ở đây: chính workflow trên GitHub (cần repo trên GitHub) và việc đẩy image lên GHCR.
export MSYS_NO_PATHCONV=1
set -o pipefail   # mã thoát của cả đường ống, để bước test đỏ báo đúng mã khác 0
cd "$(dirname "$0")"
AQUI="$(pwd -W 2>/dev/null || pwd)"
TINH_TIEN=src/main/java/vn/moc/orderapi/TinhTien.java

chay() { echo "\$ $*"; eval "$@" 2>&1; echo "[mã thoát $?]"; echo; }
nhan() { echo; echo "################ $*"; }
cp $TINH_TIEN /tmp/TinhTien.java.goc

ACTIONLINT="docker run --rm -v \"$AQUI\":/repo -w /repo rhysd/actionlint:1.7.12 -no-color"
MVN="docker run --rm -v \"$AQUI\":/app -v moc-m2-demo:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn -B verify"

nhan "1. Kiểm cú pháp workflow bằng actionlint: file đúng"
chay "$ACTIONLINT .github/workflows/ci.yml"

nhan "2. actionlint với workflow cố ý viết sai"
chay "$ACTIONLINT vi-du-loi/ci-sai.yml"

nhan "3. Job test: mvn -B verify (chỉ in các dòng tổng kết)"
chay "$MVN 2>&1 | grep -E 'Tests run:|BUILD|Total time'"

nhan "4. Job test khi có một test đỏ (đổi >= thành > trong TinhTien.java)"
sed -i 's/tongTam >= NGUONG_GIAM_GIA/tongTam > NGUONG_GIAM_GIA/' $TINH_TIEN
chay "$MVN 2>&1 | grep -E 'Tests run:|FAIL|expected|BUILD'"
cp /tmp/TinhTien.java.goc $TINH_TIEN

nhan "5. Job image: build image (chưa đẩy), gắn nhãn theo commit như type=sha của metadata-action"
SHA=$(git rev-parse --short=7 HEAD)
chay "docker build -q -t order-api:sha-$SHA ."
chay "docker images order-api:sha-$SHA"
