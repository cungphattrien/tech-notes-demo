#!/usr/bin/env bash
# Chạy trong container khach: bash /kich-ban/khach.sh <phan>. Mỗi phần in lệnh (dòng bắt đầu bằng $) rồi output thật.
chay() { echo "\$ $*"; eval "$@"; echo "[mã thoát $?]"; echo; }

case "$1" in
ip)
  chay "ip -4 addr show eth0 | grep inet"
  chay "ip route"
  ;;
dns)
  chay "grep -v '^#' /etc/resolv.conf"
  chay "getent hosts may-chu"
  chay "dig may-chu +noall +answer"
  chay "getent hosts may-chu-sai.invalid"
  chay "curl -sS --connect-timeout 3 http://may-chu-sai.invalid:8080/health"
  # Tên miền thật: câu trả lời (IP, TTL) phụ thuộc thời điểm và vị trí chạy, và cần có mạng ra ngoài
  chay "dig example.com +noall +answer"
  ;;
tcp)
  chay "curl -sv --connect-timeout 3 http://may-chu:8080/health 2>&1 | grep -E '^(\*   Trying|\* Connected|> GET|< HTTP|ok)'"
  chay "nc -zv -w 3 may-chu 8080"
  chay "nc -zv -w 3 may-chu 8082"
  chay "nc -zv -w 3 may-chu 8081"
  chay "curl -sS --connect-timeout 3 http://may-chu:8082/health"
  chay "curl -sS --connect-timeout 3 http://may-chu:8081/health"
  ;;
buoc)
  # Mốc thời gian (giây, tính từ lúc bắt đầu) mà từng bước xong: tra DNS, nối TCP, bắt tay TLS (0 nếu không có TLS)
  F='dns %{time_namelookup}  tcp %{time_connect}  tls %{time_appconnect}\n'
  chay "curl -s -o /dev/null -w '$F' http://may-chu:8080/health"
  chay "curl -s -o /dev/null -w '$F' --cacert /certs/ca.crt https://may-chu:8443/health"
  ;;
tls)
  chay "curl -sS https://may-chu:8443/health"
  chay "curl -sS -w '\n' --cacert /certs/ca.crt https://may-chu:8443/health"
  chay "curl -sv --cacert /certs/ca.crt https://may-chu:8443/health 2>&1 | grep -E 'SSL connection|subject:|issuer:|SSL certificate verify|< HTTP|^ok'"
  IP=$(getent hosts may-chu | cut -d' ' -f1)
  chay "curl -sS --cacert /certs/ca.crt https://$IP:8443/health"
  chay "curl -sSk -w '\n' https://$IP:8443/health"
  chay "openssl x509 -in /certs/server.crt -noout -subject -issuer -dates -ext subjectAltName"
  chay "openssl s_client -connect may-chu:8443 -servername may-chu -CAfile /certs/ca.crt </dev/null 2>&1 | grep -E 'New, |Verification|Verify return'"
  ;;
*)
  echo "dùng: khach.sh ip|dns|tcp|buoc|tls"; exit 2 ;;
esac
