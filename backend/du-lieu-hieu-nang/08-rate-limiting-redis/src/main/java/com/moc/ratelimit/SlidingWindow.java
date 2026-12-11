package com.moc.ratelimit;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/** Sliding window: counts the requests within the last windowMs, counting back from now. The logic is in a Lua script. */
public class SlidingWindow implements RateLimiter {

    private final StringRedisTemplate redis;
    private final int limit;
    private final long windowMs;
    private final DefaultRedisScript<List> script;

    @SuppressWarnings("rawtypes")
    public SlidingWindow(StringRedisTemplate redis, int limit, long windowMs) {
        this.redis = redis;
        this.limit = limit;
        this.windowMs = windowMs;
        // Load the script content ONCE into a string. With setLocation(...) Spring checks the file's modification time on every call.
        this.script = new DefaultRedisScript<>(readScript(), List.class);
    }

    private static String readScript() {
        try {
            return new String(new ClassPathResource("scripts/sliding-window.lua").getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Decision tryAcquire(String key) {
        List<?> decision = redis.execute(script, List.of("rl:sliding:" + key),
                String.valueOf(windowMs), String.valueOf(limit), UUID.randomUUID().toString());
        return new Decision(((Number) decision.get(0)).longValue() == 1, ((Number) decision.get(1)).longValue(), ((Number) decision.get(2)).longValue());
    }
}
