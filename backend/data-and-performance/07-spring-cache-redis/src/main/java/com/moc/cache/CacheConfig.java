package com.moc.cache;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.time.Duration;
import java.util.Map;

/** Enables caching and sets a separate time to live (TTL) for every cache. There are two cache managers: one with the default writer (no lock), one with the locking writer. */
@Configuration
@EnableCaching
class CacheConfig {

    private static RedisCacheConfiguration ttl(int giay) {
        return RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofSeconds(giay));
    }

    /** The default cache manager: a non-locking writer (the default of Spring Data Redis, favouring throughput). */
    @Bean
    @Primary
    RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        return RedisCacheManager.builder(factory)
                .cacheDefaults(ttl(60))
                .withInitialCacheConfigurations(Map.of(
                        "top-items", ttl(60),
                        // the caches below expire after 2 seconds, for the experiment "the cache expires just when many people ask"
                        "top-items-fast", ttl(2),
                        "top-items-sync", ttl(2),
                        "top-items-refresh", ttl(2)))
                .build();
    }

    /** A cache manager with the locking writer: Spring Data Redis puts a lock in Redis so commands on the same cache do not overlap. */
    @Bean
    RedisCacheManager lockingCacheManager(RedisConnectionFactory factory) {
        return RedisCacheManager.builder(RedisCacheWriter.lockingRedisCacheWriter(factory))
                .cacheDefaults(ttl(60))
                .withInitialCacheConfigurations(Map.of("top-items-sync-locking", ttl(2)))
                .build();
    }
}
