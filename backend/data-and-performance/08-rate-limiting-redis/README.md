# Part 8 (stage 3): Rate limiting with Redis in Spring Boot

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). Spring Boot 4.1.2, Java 25, Redis 8. The data of the Moc shop is illustrative;
the measurements are numbers from the machine that ran the demo (12 cores, Docker Desktop), a single machine.

Three ways of limiting the rate, behind the same interface `RateLimiter.tryAcquire(key)`: `ReadThenIncrementWrong` (read then increment, the wrong way), `FixedWindow` (`INCR` with `EXPIRE`, time split into equal chunks),
and `SlidingWindow` (a sorted set with the Lua script `src/main/resources/scripts/sliding-window.lua`, counting within the latest period counted back from now).
`RateLimitInterceptor` puts the sliding window in front of every `/api/**` path: over the limit it returns `429` with `Retry-After`; if Redis does not answer it lets the request pass (fail open).

## Run

Only Docker is needed (Maven runs in a container).

```bash
docker compose up -d redis
docker compose run --rm scenario   # three algorithm experiments (race, chunk boundary, time per check); the first run takes a few minutes to download libraries
bash run-http.sh                   # runs the API on port 8082 and calls it with curl: 429, Retry-After, different keys, Redis stops answering
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` (the script already does). `sample-output.txt` is the output of one run of both parts; the number of requests "allowed" by the read-then-increment way differs between runs
(in another run I saw 27 and 12 instead of 100 and 97). Note when loading the Lua script: use `new DefaultRedisScript<>(string, List.class)`; with `setLocation(...)` Spring checks the file's modification time on every call,
and with the project folder mounted from Windows into Docker every call took about 11.6 ms instead of about 0.3 ms. Clean up: `docker compose down -v`.
