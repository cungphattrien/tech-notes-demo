# Part 14 (stage 3): Keeping the cache and PostgreSQL in step

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). Spring Boot 4.1.2, Java 25, PostgreSQL 17, Redis 8. A tiny `menu_items` table (id, name, price, version) is read through a Redis cache (cache-aside).
The price of the Moc shop items is illustrative; the measurements are numbers from one machine (Docker Desktop on Windows), a single run.

`MenuStore.java` reads through the cache and changes a price in four ways (update then delete, delete then update, double delete, versioned write with a Lua compare-and-set).
`ConsistencyScenario.java` runs three experiments: one forced unlucky order of events, the same race left to chance 2,000 times per strategy, and a hot key read with and without a local copy.

## Run

Only Docker is needed (Maven runs in a container).

```bash
docker compose up -d db redis
docker compose run --rm scenario      # about a minute; experiment 3 reads one key 800,000 times through Redis
docker compose down -v
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` before the `docker` commands. `sample-output.txt` is the output of one run.
