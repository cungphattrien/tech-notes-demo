# Part 7 (stage 4): Nginx reverse proxy and HTTPS for Spring Boot

Series: Deploy Spring Boot to AWS with CI/CD (`deploy-spring-boot-aws`). A trimmed-down `order-api` (Spring Boot 4.1.2, Java 25, only Spring MVC) behind nginx 1.30.9
(image `nginx:1.30`). The application has `/health`, `/caller` (shows the protocol and the caller address that the application sees) and `/slow?seconds=N` (answers N seconds late). The data of the Moc shop is illustrative.

## Run

Only Docker is needed. The certificates are created by `make-certs.sh` (the demo's own CA and a certificate for `localhost`, valid for 30 days), they are in `certs/` and are not committed.

```bash
bash make-certs.sh                # creates certs/ca.crt, server.crt, server.key
docker compose up -d --build      # nginx opens ports 8080 (HTTP) and 8443 (HTTPS); the application opens no port to your machine
curl --cacert certs/ca.crt https://localhost:8443/health
FORWARD_HEADERS=framework docker compose up -d app   # make the application trust the X-Forwarded-* headers
bash run-demo.sh                  # runs the whole script and prints the result
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` (the scripts already do). `sample-output.txt` is the output of one run; the IP addresses in the Docker network, the times in the log and the durations
differ between runs. A browser will not trust the CA of the demo until you add it to its trust store; the HSTS header of the demo has only `max-age=60`. Clean up: `docker compose down`
and delete the folder `certs/`.
