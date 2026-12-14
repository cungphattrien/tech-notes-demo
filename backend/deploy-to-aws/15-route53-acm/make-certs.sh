#!/usr/bin/env bash
# Makes a throw-away certificate authority and one server certificate for api.moc-shop.example. Needs openssl. Writes to ./certs.
set -eu
export MSYS_NO_PATHCONV=1   # Git Bash on Windows would otherwise rewrite the "/CN=..." arguments as file paths
cd "$(dirname "$0")"
mkdir -p certs && cd certs
openssl req -x509 -newkey rsa:2048 -nodes -keyout ca.key -out ca.crt -days 30 -subj "/CN=Moc Lab Root CA" 2>/dev/null
openssl req -newkey rsa:2048 -nodes -keyout server.key -out server.csr -subj "/CN=api.moc-shop.example" 2>/dev/null
printf "subjectAltName=DNS:api.moc-shop.example\n" > san.ext
openssl x509 -req -in server.csr -CA ca.crt -CAkey ca.key -CAcreateserial -out server.crt -days 30 -extfile san.ext 2>/dev/null
cat server.crt server.key > server.pem
openssl x509 -in server.crt -noout -subject -issuer -ext subjectAltName -dates
