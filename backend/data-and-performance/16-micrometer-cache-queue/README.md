# Part 16 (stage 3): Measuring cache hit rate and queue depth with Micrometer

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). Spring Boot 4.1.2, Java 25, Redis 8, Micrometer from Actuator.

A small Spring Boot app with Redis as the cache store, and a scenario that runs five experiments and reads every number back through the real
`/actuator/metrics` and `/actuator/prometheus` endpoints:

1. Hit rate of two caches under the same traffic (key per dish vs key per dish and customer).
2. A counter only goes up: the hit rate since start vs the hit rate of the last window, after Redis is flushed.
3. A queue depth gauge while orders come in faster than a worker takes them, then drain with more workers.
4. A gauge on an object nobody else holds (weak reference, the value becomes `NaN`).
5. A tag with many values (order id) vs few values (status): meters and size of `/actuator/prometheus`.

Honest scope: there is no database (a 2 ms sleep stands in for the query) and the queue is an in-memory `LinkedBlockingQueue`, not a broker.
There is no Prometheus server and no dashboard; only the endpoints a scraper would read. One run, one machine.

## Run

```bash
docker compose up -d redis
docker compose run --rm scenario      # about 40 seconds after Maven has downloaded dependencies
docker compose down -v
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` first. `sample-output.txt` is the output of one run; the hit rates were identical on a second run (fixed random seed), the queue depth and the wait time vary.

## Notes

- `spring.cache.redis.enable-statistics: true` is needed, otherwise the Redis cache counts nothing.
- `spring.cache.cache-names` is set on purpose: in a first run without it, `GET /actuator/metrics/cache.gets` returned no data, so the metric was not there.
  My reading is that Spring Boot binds the metrics only to caches that exist at startup, and Redis caches are otherwise created on first use. I did not read the code to confirm that.
- In experiment 1, `menu-by-item` shows 200 misses but our own counter shows 199 loads: the first miss happened in step 0, before the counter was read.
