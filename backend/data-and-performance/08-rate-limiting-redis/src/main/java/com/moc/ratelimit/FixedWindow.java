package com.moc.ratelimit;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

/**
 * Fixed window: splits time into equal chunks (for example 10 seconds), one counter per chunk.
 * INCR is an atomic command so the count is right; the counter of an old chunk expires by itself.
 */
public class FixedWindow implements RateLimiter {

    private final StringRedisTemplate redis;
    private final int limit;
    private final long windowMs;

    public FixedWindow(StringRedisTemplate redis, int limit, long windowMs) {
        this.redis = redis;
        this.limit = limit;
        this.windowMs = windowMs;
    }

    @Override
    public Decision tryAcquire(String key) {
        long chunk = System.currentTimeMillis() / windowMs;            // which chunk we are in
        String counterKey = "rl:fixed:" + key + ":" + chunk;
        Long count = redis.opsForValue().increment(counterKey);
        if (count != null && count == 1) {
            redis.expire(counterKey, Duration.ofMillis(windowMs * 2));          // clean up the counter of this chunk after the chunk has passed
        }
        long remaining = (chunk + 1) * windowMs - System.currentTimeMillis();
        boolean allowed = count != null && count <= limit;
        return new Decision(allowed, count == null ? 0 : count, allowed ? 0 : remaining);
    }
}
