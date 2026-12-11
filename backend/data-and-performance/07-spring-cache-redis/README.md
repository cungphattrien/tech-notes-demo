# Part 7 (stage 3): Caching with @Cacheable, stale data and cache stampede

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). Spring Boot 4.1.2, Java 25, PostgreSQL 17, Redis 8. The data of the Moc shop is illustrative:
the same 2,090,085 orders as part 2 (`../02-index-explain/db/`), and the "top 3 items per month" report is a real query over that data. The measurements are numbers from the machine
that ran the demo (12 cores, Docker Desktop), a single machine.

`ReportService.java` has the report query and the ways of putting a cache on top of it: a plain `@Cacheable`, fast expiry (2 seconds), `sync = true`, `sync = true` with a locking cache manager,
refresh before expiry with `@CachePut`, `@CacheEvict`, and a call from the same class (the cache does not work). `CacheScenario.java` runs four experiments. `CacheConfig.java` has two
`RedisCacheManager` beans: the default one (non-locking writer) and `lockingCacheManager` (`RedisCacheWriter.lockingRedisCacheWriter`).

## Run

Only Docker is needed (Maven runs in a container). The first time, `db` takes about a minute to load the 2 million orders; the healthcheck uses `pg_isready -h localhost` so it only reports
ready when the real PostgreSQL listens over TCP (not the temporary server used during initialisation).

```bash
docker compose up -d db redis
docker compose run --rm scenario      # runs all four experiments; experiment 4 takes a few minutes because 100 heavy queries run at once, several times
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` before the `docker` commands. `sample-output.txt` is the output of one run; the times differ between runs.
`compose.yaml` sets `shm_size: 256mb` for PostgreSQL: with Docker's default of 64 MB, 100 parallel queries fail with
`could not resize shared memory segment ... No space left on device`. Clean up: `docker compose down -v`.
