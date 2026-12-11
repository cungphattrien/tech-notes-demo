# Part 2 (stage 4): Network basics for backend, TCP/IP, DNS and HTTPS/TLS

Series: Deploy Spring Boot to AWS with CI/CD (`deploy-spring-boot-aws`). This part is independent and does not need `order-api`.
Two containers in the same Docker network: `server` (runs `MocServer.java`, a minimal version with only `/health`, on ports 8080 and 8081, a TLS layer made with `socat` on port 8443,
`iptables` blocks port 8081, nobody listens on port 8082) and `client` (only to type commands). The certificates are issued by the demo's own CA
(`Moc Demo CA`), created when `server` starts and stored in the volume `certs`; no key or certificate is in the repo.
The data of the Moc shop is illustrative; the IP addresses (for example 172.30.0.x, or 192.168.0.x) are given by Docker, so they can differ on your machine.

## Run

```bash
docker compose up -d --build       # builds the image (Ubuntu 26.04 + JDK 25 + network tools) and starts the two machines
# wait a few seconds until `docker logs moc-server` has the line "Moc server running on port 8081"
bash run-demo.sh                   # runs the whole script: ip, dns, tcp, 3-step handshake, time of each step, tls
docker compose exec client bash    # or enter the client machine and type the commands of the post yourself
```

`run-demo.sh` runs on your machine and calls `docker compose exec`; the commands of the client are in `scripts/client.sh`, the firewall and certificates in
`scripts/server.sh`. `sample-output.txt` is the output of one run (the source port in the tcpdump part, the certificate dates and the TTL of
`dig example.com` differ on every run; the command `dig example.com` needs your machine to have internet access).
Clean up: `docker compose down -v`.
