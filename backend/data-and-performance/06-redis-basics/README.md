# Part 6 (stage 3): Redis basics for Java backend developers

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). This part is self-contained and does not need `order-api`. Redis 8.12.2 (image `redis:8`),
Spring Boot 4.1.2, Java 25. The data of the Moc shop is illustrative; the measurements are numbers from the machine that ran the demo (12 cores, Docker Desktop), a single machine.

Two parts: `scripts/01-redis-cli.sh` types `redis-cli` commands for the data types (string, TTL, hash, list, set, sorted set), and `src/` is a Spring Boot app
that uses `StringRedisTemplate`: a SET with a time to live, then 100 customers buying 1 flan each while the stock is 10, in two ways (read then write, and `DECR`).

## Run

Only Docker is needed (Maven runs in a container).

```bash
docker compose up -d redis              # Redis on port 6380 of your machine
bash scripts/01-redis-cli.sh            # the data types; or type by hand: docker exec -it moc-redis redis-cli
docker compose run --rm scenario        # the Java app: TTL and 100 customers buying flans (the first run takes a few minutes to download libraries)
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` before the `docker` commands. `sample-output.txt` is the output of one run of both parts; the times
differ between runs, and so does the "stock" value of the read-then-write way. Clean up: `docker compose down -v`.
