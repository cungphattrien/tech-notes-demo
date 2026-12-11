package com.moc.ratelimit;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/** Three experiments about rate limiting algorithms. Only runs with the profile "scenario". */
@Component
@Profile("scenario")
class RateLimitScenario implements ApplicationRunner {

    private final StringRedisTemplate redis;

    RateLimitScenario(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        redis.getConnectionFactory().getConnection().serverCommands().flushAll();

        System.out.println("=== 1. 100 threads call at the same time, limit of 10 requests per 60 seconds (3 rounds per way) ===");
        System.out.printf("%-30s %12s %10s%n", "Way (round)", "allowed", "blocked");
        for (int round = 1; round <= 3; round++) {
            System.out.println(concurrentRun("read then increment (wrong) (" + round + ")", new ReadThenIncrementWrong(redis, 10)));
            System.out.println(concurrentRun("fixed window, INCR (" + round + ")", new FixedWindow(redis, 10, 60_000)));
            System.out.println(concurrentRun("sliding window, Lua (" + round + ")", new SlidingWindow(redis, 10, 60_000)));
        }
        System.out.println();

        System.out.println("=== 2. The boundary between two chunks: limit of 5 requests per 2 seconds; send 5 requests just before the boundary and 5 just after ===");
        System.out.println(boundaryTest("fixed window", new FixedWindow(redis, 5, 2000)));
        System.out.println(boundaryTest("sliding window", new SlidingWindow(redis, 5, 2000)));
        System.out.println();

        System.out.println("=== 3. Time per check (2,000 sequential calls, always allowed) ===");
        System.out.println(measureTime("fixed window (INCR + EXPIRE)", new FixedWindow(redis, 1_000_000, 60_000)));
        System.out.println(measureTime("sliding window (Lua)", new SlidingWindow(redis, 1_000_000, 60_000)));
    }

    /** 100 threads call tryAcquire() with exactly one key, counting how many pass. */
    private String concurrentRun(String label, RateLimiter rateLimiter) throws Exception {
        String key = "round-" + UUID.randomUUID();
        ExecutorService pool = Executors.newFixedThreadPool(100);
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            tasks.add(pool.submit(() -> {
                startSignal.await();
                return rateLimiter.tryAcquire(key).allowed();
            }));
        }
        startSignal.countDown();
        int allowed = 0;
        try {
            for (Future<Boolean> f : tasks) if (f.get()) allowed++;
        } finally {
            pool.shutdown();
        }
        return String.format("%-30s %12d %10d", label, allowed, 100 - allowed);
    }

    /** Wait until 100 ms before the chunk boundary (by the clock), send 5 requests, wait past the boundary, send 5 more. */
    private String boundaryTest(String label, RateLimiter rateLimiter) throws Exception {
        long window = 2000;
        long waitMs = window - (System.currentTimeMillis() % window) - 100;
        if (waitMs < 0) waitMs += window;
        Thread.sleep(waitMs);
        String key = "ranh-" + UUID.randomUUID();
        long startedAt = System.currentTimeMillis();
        int before = countAllowed(rateLimiter, key, 5);
        Thread.sleep(200);
        int after = countAllowed(rateLimiter, key, 5);
        long elapsed = System.currentTimeMillis() - startedAt;
        return String.format("%-18s 5 requests before the boundary: allowed %d; 5 requests after the boundary: allowed %d; total within %d ms: %d", label, before, after, elapsed, before + after);
    }

    private int countAllowed(RateLimiter rateLimiter, String key, int times) {
        int allowed = 0;
        for (int i = 0; i < times; i++) if (rateLimiter.tryAcquire(key).allowed()) allowed++;
        return allowed;
    }

    private String measureTime(String label, RateLimiter rateLimiter) {
        String key = "tg-" + UUID.randomUUID();
        for (int i = 0; i < 300; i++) rateLimiter.tryAcquire(key);      // warm-up
        Function<Integer, Long> runN = n -> {
            long t0 = System.nanoTime();
            for (int i = 0; i < n; i++) rateLimiter.tryAcquire(key);
            return (System.nanoTime() - t0) / 1000;
        };
        long micros = runN.apply(2000);
        return String.format("%-34s %7.0f microseconds per call", label, micros / 2000.0);
    }
}
