package com.moc.ratelimit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
class RateLimitConfig {

    /** The way of limiting that the API uses: a sliding window with a Lua script. */
    @Bean
    RateLimiter rateLimiter(StringRedisTemplate redis,
                    @Value("${moc.rate-limit.limit}") int limit,
                    @Value("${moc.rate-limit.window-ms}") long windowMs) {
        return new SlidingWindow(redis, limit, windowMs);
    }
}
