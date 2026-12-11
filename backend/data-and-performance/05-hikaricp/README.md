# Part 5 (stage 3): Connection pool and HikariCP, how many connections are enough

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). This part continues part 4 (`../04-optimistic-locking/`): there, 100 threads went through
Hikari's default pool of 10 connections. This part measures how the pool size changes things. Spring Boot 4.1.2, Java 25, PostgreSQL 17.
The data of the Moc shop is illustrative; the measurements are numbers from the machine that ran the demo (12 cores, Docker Desktop), a single machine.

`HikariLab.java` runs five experiments: (1) the default configuration of the pool Spring Boot creates, (2) 400 queries from 100 threads with a pool of 1 to 64 connections,
for two kinds of query (CPU-heavy and mostly waiting), (3) the pool runs out of connections and the error message, (4) `leakDetectionThreshold` catches a connection held too long,
(5) a pool bigger than PostgreSQL's `max_connections`. Every experiment creates its own `HikariDataSource` so the configuration is easy to change; experiment 1 uses the pool Spring Boot creates.

## Run

Only Docker is needed (Maven runs in a container).

```bash
docker compose up -d db           # PostgreSQL 17 on port 5444
docker compose run --rm scenario  # runs all five experiments (the first run takes a few minutes to download libraries)
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` before the `docker` commands. `sample-output.txt` is the output of one run; the times differ between
runs and between machines. Clean up: `docker compose down -v`.
