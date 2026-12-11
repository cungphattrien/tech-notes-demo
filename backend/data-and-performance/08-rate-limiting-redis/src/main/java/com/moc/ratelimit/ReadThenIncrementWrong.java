package com.moc.ratelimit;

import org.springframework.data.redis.core.StringRedisTemplate;

/** The WRONG way: read the counter and increment it if the limit is not reached. Between "read" and "increment" many requests slip in. */
public class ReadThenIncrementWrong implements RateLimiter {

    private final StringRedisTemplate redis;
    private final int limit;

    public ReadThenIncrementWrong(StringRedisTemplate redis, int limit) {
        this.redis = redis;
        this.limit = limit;
    }

    @Override
    public Decision tryAcquire(String key) {
        String counterKey = "rl:wrong:" + key;
        String current = redis.opsForValue().get(counterKey);
        long count = current == null ? 0 : Long.parseLong(current);
        if (count >= limit) return new Decision(false, count, 0);
        redis.opsForValue().increment(counterKey);
        return new Decision(true, count + 1, 0);
    }
}
