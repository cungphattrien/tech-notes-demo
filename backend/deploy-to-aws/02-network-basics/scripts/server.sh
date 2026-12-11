#!/usr/bin/env bash
# Runs in the server container (root). Creates the certificates, builds the firewall, then opens the ports for the client to try.
set -e
cd /certs
if [ ! -f ca.crt ]; then
  # The demo's own CA (like an organization that issues certificates, but trusted only in this post)
  openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes -days 30 \
    -keyout ca.key -out ca.crt -subj "/CN=Moc Demo CA" 2>/dev/null
  # The server's certificate: valid only for the name server
  openssl req -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes \
    -keyout server.key -out server.csr -subj "/CN=server" 2>/dev/null
  printf "subjectAltName=DNS:server\n" > san.ext
  openssl x509 -req -in server.csr -CA ca.crt -CAkey ca.key -CAcreateserial \
    -days 30 -extfile san.ext -out server.crt 2>/dev/null
  chmod 644 ca.crt server.crt
fi
# Port 8081 is abandoned by the firewall (DROP), like a security group that does not open the port
iptables -A INPUT -p tcp --dport 8081 -j DROP
# 8080: the HTTP application. 8081: the same application but blocked. 8082: nobody is listening.
su moc -c "PORT=8080 $JAVA_HOME/bin/java /home/moc/moc-app/MocServer.java" &
su moc -c "PORT=8081 $JAVA_HOME/bin/java /home/moc/moc-app/MocServer.java" &
# 8443: a TLS layer in front of the application (like nginx or a load balancer that removes TLS and passes plain HTTP to the application)
socat OPENSSL-LISTEN:8443,reuseaddr,fork,cert=/certs/server.crt,key=/certs/server.key,verify=0 TCP:127.0.0.1:8080 &
wait
