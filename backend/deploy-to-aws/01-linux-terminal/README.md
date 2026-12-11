# Part 1 (stage 4): Linux and terminal basics for backend developers

Series: Deploy Spring Boot to AWS with CI/CD (`deploy-spring-boot-aws`). This part is independent and does not need `order-api`.
`app/MocServer.java` is a small HTTP server (JDK only) standing in for `order-api` so you can try Linux commands: `/health`, `/orders/{id}`
(order 13 fails on purpose), the port is read from the variable `PORT`, and it logs when it receives the stop signal. The data of the Moc shop is illustrative.

## Run

```bash
docker build -t moc-linux .                 # Ubuntu 26.04 + JDK 25 (Temurin 25.0.5), a normal user called moc
docker run --rm -it moc-linux               # opens a shell, type the commands of the post yourself
# or run the whole script and see the result (on Git Bash for Windows add MSYS_NO_PATHCONV=1 and use a Windows path for -v):
docker run --rm -v "$PWD/run-demo.sh:/home/moc/run-demo.sh:ro" moc-linux bash /home/moc/run-demo.sh
```

`sample-output.txt` is the output of one run of `run-demo.sh` (the times in the log differ on every run, the PIDs can differ).
