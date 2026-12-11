#!/usr/bin/env bash
# Runs in the client container: bash /scripts/client.sh <part>. Every part prints the command (the line starting with $) then the real output.
run() { echo "\$ $*"; eval "$@"; echo "[exit code $?]"; echo; }

case "$1" in
ip)
  run "ip -4 addr show eth0 | grep inet"
  run "ip route"
  ;;
dns)
  run "grep -v '^#' /etc/resolv.conf"
  run "getent hosts server"
  run "dig server +noall +answer"
  run "getent hosts wrong-server.invalid"
  run "curl -sS --connect-timeout 3 http://wrong-server.invalid:8080/health"
  # A real domain: the answer (IP, TTL) depends on the time and the place of the run, and it needs internet access
  run "dig example.com +noall +answer"
  ;;
tcp)
  run "curl -sv --connect-timeout 3 http://server:8080/health 2>&1 | grep -E '^(\*   Trying|\* Connected|> GET|< HTTP|ok)'"
  run "nc -zv -w 3 server 8080"
  run "nc -zv -w 3 server 8082"
  run "nc -zv -w 3 server 8081"
  run "curl -sS --connect-timeout 3 http://server:8082/health"
  run "curl -sS --connect-timeout 3 http://server:8081/health"
  ;;
steps)
  # The moments (seconds, counted from the start) at which each step is done: DNS lookup, TCP connect, TLS handshake (0 if there is no TLS)
  F='dns %{time_namelookup}  tcp %{time_connect}  tls %{time_appconnect}\n'
  run "curl -s -o /dev/null -w '$F' http://server:8080/health"
  run "curl -s -o /dev/null -w '$F' --cacert /certs/ca.crt https://server:8443/health"
  ;;
tls)
  run "curl -sS https://server:8443/health"
  run "curl -sS -w '\n' --cacert /certs/ca.crt https://server:8443/health"
  run "curl -sv --cacert /certs/ca.crt https://server:8443/health 2>&1 | grep -E 'SSL connection|subject:|issuer:|SSL certificate verify|< HTTP|^ok'"
  IP=$(getent hosts server | cut -d' ' -f1)
  run "curl -sS --cacert /certs/ca.crt https://$IP:8443/health"
  run "curl -sSk -w '\n' https://$IP:8443/health"
  run "openssl x509 -in /certs/server.crt -noout -subject -issuer -dates -ext subjectAltName"
  run "openssl s_client -connect server:8443 -servername server -CAfile /certs/ca.crt </dev/null 2>&1 | grep -E 'New, |Verification|Verify return'"
  ;;
*)
  echo "usage: client.sh ip|dns|tcp|steps|tls"; exit 2 ;;
esac
