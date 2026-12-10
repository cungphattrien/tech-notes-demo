package vn.moc.cache;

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

/** Bật cache và đặt thời gian sống (TTL) riêng cho từng cache. Có hai cache manager: một dùng writer mặc định (không khóa), một dùng writer có khóa. */
@Configuration
@EnableCaching
class CauHinhCache {

    private static RedisCacheConfiguration ttl(int giay) {
        return RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofSeconds(giay));
    }

    /** Cache manager mặc định: writer không khóa (mặc định của Spring Data Redis, ưu tiên thông lượng). */
    @Bean
    @Primary
    RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        return RedisCacheManager.builder(factory)
                .cacheDefaults(ttl(60))
                .withInitialCacheConfigurations(Map.of(
                        "top-mon", ttl(60),
                        // các cache dưới đây hết hạn sau 2 giây, cho thí nghiệm "cache hết hạn đúng lúc nhiều người hỏi"
                        "top-mon-nhanh", ttl(2),
                        "top-mon-sync", ttl(2),
                        "top-mon-lam-moi", ttl(2)))
                .build();
    }

    /** Cache manager dùng writer có khóa: Spring Data Redis đặt một khóa trong Redis để các lệnh trên cùng cache không chồng nhau. */
    @Bean
    RedisCacheManager cacheManagerKhoa(RedisConnectionFactory factory) {
        return RedisCacheManager.builder(RedisCacheWriter.lockingRedisCacheWriter(factory))
                .cacheDefaults(ttl(60))
                .withInitialCacheConfigurations(Map.of("top-mon-sync-khoa", ttl(2)))
                .build();
    }
}
