package com.moc.consistency;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.LockSupport;

/** Reads a menu item through a Redis cache (cache-aside) and changes its price in four different ways. */
@Component
class MenuStore {

    /** What the cache holds: "price@version", for example "1200@2". */
    record Cached(long price, long version) {
        String encode() { return price + "@" + version; }
        static Cached decode(String text) {
            int at = text.indexOf('@');
            return new Cached(Long.parseLong(text.substring(0, at)), Long.parseLong(text.substring(at + 1)));
        }
    }

    enum Strategy {
        UPDATE_THEN_DELETE,   // 1. update the database, then delete the cache key
        DELETE_THEN_UPDATE,   // 2. delete the cache key, then update the database
        DOUBLE_DELETE,        // 3. like 1, then delete the key again after a short delay
        VERSIONED_WRITE       // 4. update the database, then write the new value into the cache only if it is newer
    }

    static final Duration TTL = Duration.ofMinutes(5);
    static final long DOUBLE_DELETE_DELAY_MS = 50;

    // Writes the value only when the key is empty or holds an older version. Runs atomically inside Redis.
    private static final DefaultRedisScript<Long> SET_IF_NEWER = new DefaultRedisScript<>("""
            local current = redis.call('GET', KEYS[1])
            if current then
              local currentVersion = tonumber(string.match(current, '@(%d+)$'))
              if currentVersion >= tonumber(ARGV[2]) then return 0 end
            end
            redis.call('SET', KEYS[1], ARGV[1], 'EX', ARGV[3])
            return 1
            """, Long.class);

    private final JdbcClient db;
    private final StringRedisTemplate redis;

    MenuStore(JdbcClient db, StringRedisTemplate redis) {
        this.db = db;
        this.redis = redis;
    }

    static String key(long id) { return "menu:" + id; }

    Cached readFromDatabase(long id) {
        return db.sql("SELECT price, version FROM menu_items WHERE id = :id").param("id", id)
                .query((rs, n) -> new Cached(rs.getLong("price"), rs.getLong("version"))).single();
    }

    Cached readFromCache(long id) {
        String text = redis.opsForValue().get(key(id));
        return text == null ? null : Cached.decode(text);
    }

    /** Cache-aside read: on a miss, read the database, then fill the cache. {@code pauseMicros} imitates a slow moment (GC, network). */
    Cached read(long id, long maxPauseMicros) {
        Cached hit = readFromCache(id);
        if (hit != null) return hit;
        Cached fresh = readFromDatabase(id);
        if (maxPauseMicros > 0) LockSupport.parkNanos(ThreadLocalRandom.current().nextLong(maxPauseMicros) * 1000);
        redis.execute(SET_IF_NEWER, List.of(key(id)), fresh.encode(), String.valueOf(fresh.version()), String.valueOf(TTL.toSeconds()));
        return fresh;
    }

    /** Plain fill used by the strategies 1 to 3: whatever the reader read is written, even if it is old. */
    Cached readPlain(long id, long maxPauseMicros) {
        Cached hit = readFromCache(id);
        if (hit != null) return hit;
        Cached fresh = readFromDatabase(id);
        if (maxPauseMicros > 0) LockSupport.parkNanos(ThreadLocalRandom.current().nextLong(maxPauseMicros) * 1000);
        redis.opsForValue().set(key(id), fresh.encode(), TTL);
        return fresh;
    }

    Cached updatePrice(long id, long newPrice) {
        return db.sql("UPDATE menu_items SET price = :price, version = version + 1 WHERE id = :id RETURNING price, version")
                .param("price", newPrice).param("id", id)
                .query((rs, n) -> new Cached(rs.getLong("price"), rs.getLong("version"))).single();
    }

    void changePrice(Strategy strategy, long id, long newPrice) {
        switch (strategy) {
            case UPDATE_THEN_DELETE -> { updatePrice(id, newPrice); redis.delete(key(id)); }
            case DELETE_THEN_UPDATE -> { redis.delete(key(id)); updatePrice(id, newPrice); }
            case DOUBLE_DELETE -> {
                updatePrice(id, newPrice);
                redis.delete(key(id));
                sleep(DOUBLE_DELETE_DELAY_MS);
                redis.delete(key(id));
            }
            case VERSIONED_WRITE -> {
                Cached updated = updatePrice(id, newPrice);
                redis.execute(SET_IF_NEWER, List.of(key(id)), updated.encode(), String.valueOf(updated.version()), String.valueOf(TTL.toSeconds()));
            }
        }
    }

    /** The reader that goes with each strategy: the versioned one uses the compare-and-set fill, the others a plain fill. */
    Cached readFor(Strategy strategy, long id, long maxPauseMicros) {
        return strategy == Strategy.VERSIONED_WRITE ? read(id, maxPauseMicros) : readPlain(id, maxPauseMicros);
    }

    void reset(long id) {
        db.sql("UPDATE menu_items SET price = 1000, version = 1 WHERE id = :id").param("id", id).update();
        redis.delete(key(id));
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
