#!/usr/bin/env bash
# Real lab: what a client sees when it calls order-api over HTTPS with a good certificate, a wrong name, and no trust in the issuer.
# Needs docker, openssl and curl. Run: bash try-it.sh
set -u
cd "$(dirname "$0")"
NAME=api.moc-shop.example

echo "=== 1. Make a throw-away CA and a certificate for $NAME ==="
bash make-certs.sh 2>&1 | sed 's/^/  /'

echo
echo "=== 2. Start order-api and the proxy that terminates TLS ==="
docker compose --profile lab up -d --build task proxy >/dev/null 2>&1
until curl -sf -m 2 --cacert certs/ca.crt --resolve $NAME:8443:127.0.0.1 https://$NAME:8443/health >/dev/null; do sleep 1; done
echo "ready"

echo
echo "=== 3. The right way: the name matches and the client trusts the CA ==="
curl -s --cacert certs/ca.crt --resolve $NAME:8443:127.0.0.1 -w '\nhttp status %{http_code}, certificate check (0 = ok): %{ssl_verify_result}\n' https://$NAME:8443/info 2>&1 | sed 's/"host":"[^"]*"/"host":"..."/'

echo
echo "=== 4. The client does not trust the issuer ==="
curl -sS --resolve $NAME:8443:127.0.0.1 https://$NAME:8443/info 2>&1 >/dev/null | head -1; echo "curl exit code: ${PIPESTATUS[0]}"

echo
echo "=== 5. The name in the URL is not in the certificate ==="
curl -sS --cacert certs/ca.crt --resolve other.moc-shop.example:8443:127.0.0.1 https://other.moc-shop.example:8443/info 2>&1 >/dev/null | head -1; echo "curl exit code: ${PIPESTATUS[0]}"

echo
echo "=== 6. Plain HTTP is redirected, and HTTPS answers with an HSTS header ==="
curl -sI --resolve $NAME:8080:127.0.0.1 http://$NAME:8080/info | grep -iE '^(HTTP|location)'
curl -sI --cacert certs/ca.crt --resolve $NAME:8443:127.0.0.1 https://$NAME:8443/info | grep -iE '^(HTTP|strict-transport)'

echo
echo "=== 7. How many days are left on the certificate the server presents ==="
END=$(echo | openssl s_client -connect 127.0.0.1:8443 -servername $NAME 2>/dev/null | openssl x509 -noout -enddate | cut -d= -f2)
NOW_S=$(date +%s); END_S=$(date -d "$END" +%s)
echo "notAfter: $END"
echo "days left: $(( (END_S - NOW_S) / 86400 ))"

echo
echo "Clean up: docker compose --profile lab down -v && rm -rf certs"
