# Part 6 (stage 4): Docker Compose for Spring Boot, PostgreSQL and Redis

Series: Deploy Spring Boot to AWS with CI/CD (`deploy-spring-boot-aws`). Follows part 5 (`../05-docker-multi-stage/`): a trimmed-down `order-api` (Spring Boot 4.1.2, Java 25)
that saves orders in PostgreSQL (the table is created by Flyway) and counts page views with Redis. The data of the Moc shop is illustrative.

- `compose.yaml`: three services, `postgres`, `redis` and `app`, started with one command. `app` waits until PostgreSQL and Redis pass their healthcheck (`depends_on` with `condition: service_healthy`).
- `compose.wrong.yaml`: the version that is wrong on purpose (`depends_on` as a plain list, PostgreSQL starts 15 seconds late) to see `app` fail.
- `.env.example`: copy it to `.env` to change the database password. `.env` is not committed.

## Run

```bash
docker compose up -d --build
curl http://localhost:8081/info
docker compose down -v

bash run-demo.sh       # runs the whole script of the post and prints the real output
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` (`run-demo.sh` already does). `sample-output.txt` is the output of one run; the times and the container ids differ between runs.
