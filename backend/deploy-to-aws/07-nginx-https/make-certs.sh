#!/usr/bin/env bash
# Creates certificates to try HTTPS on your machine: the demo's own CA, and a certificate for the name "localhost" signed by that CA.
# It runs openssl in a container, so only Docker is needed. The result is in the folder certs/ (already in .gitignore).
# Browsers and curl will not trust this CA until you point them to it (curl --cacert certs/ca.crt).
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"
HERE="$(pwd -W 2>/dev/null || pwd)"
mkdir -p certs
docker run --rm -v "$HERE/certs":/certs -w /certs --entrypoint sh alpine/openssl -c '
  openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes -days 30 \
    -keyout ca.key -out ca.crt -subj "/CN=Moc Demo CA" 2>/dev/null
  openssl req -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes \
    -keyout server.key -out server.csr -subj "/CN=localhost" 2>/dev/null
  printf "subjectAltName=DNS:localhost,IP:127.0.0.1\n" > san.ext
  openssl x509 -req -in server.csr -CA ca.crt -CAkey ca.key -CAcreateserial -days 30 -extfile san.ext -out server.crt 2>/dev/null
  chmod 644 ca.crt server.crt server.key
'
ls certs
