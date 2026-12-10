#!/usr/bin/env bash
# Tạo chứng chỉ để thử HTTPS trên máy bạn: một CA riêng của demo, và một chứng chỉ cho tên "localhost" do CA đó ký.
# Chạy bằng openssl trong container, nên chỉ cần Docker. Kết quả nằm ở thư mục chung-chi/ (đã có trong .gitignore).
# Trình duyệt và curl sẽ không tin CA này cho tới khi bạn chỉ cho chúng (curl --cacert chung-chi/ca.crt).
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"
AQUI="$(pwd -W 2>/dev/null || pwd)"
mkdir -p chung-chi
docker run --rm -v "$AQUI/chung-chi":/chung-chi -w /chung-chi --entrypoint sh alpine/openssl -c '
  openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes -days 30 \
    -keyout ca.key -out ca.crt -subj "/CN=Moc Demo CA" 2>/dev/null
  openssl req -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes \
    -keyout server.key -out server.csr -subj "/CN=localhost" 2>/dev/null
  printf "subjectAltName=DNS:localhost,IP:127.0.0.1\n" > san.ext
  openssl x509 -req -in server.csr -CA ca.crt -CAkey ca.key -CAcreateserial -days 30 -extfile san.ext -out server.crt 2>/dev/null
  chmod 644 ca.crt server.crt server.key
'
ls chung-chi
