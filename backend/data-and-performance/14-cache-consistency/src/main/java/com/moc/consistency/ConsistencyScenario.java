package com.moc.consistency;

import com.moc.consistency.MenuStore.Cached;
import com.moc.consistency.MenuStore.Strategy;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

/** Three experiments about keeping a Redis cache and PostgreSQL in step. Only runs with the profile "scenario". */
@Component
@Profile("scenario")
class ConsistencyScenario implements ApplicationRunner {

    private static final int TRIALS = 2000;
    private static final long MAX_WRITER_DELAY_MICROS = 3000;   // the writer starts up to 3 ms after the reader
    private static final long MAX_PAUSE_MICROS = 2000;   // the reader may pause up to 2 ms between reading the database and filling the cache

    private final MenuStore store;
    private final StringRedisTemplate redis;

    ConsistencyScenario(MenuStore store, StringRedisTemplate redis) {
        this.store = store;
        this.redis = redis;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        redis.getConnectionFactory().getConnection().serverCommands().flushAll();
        for (int i = 0; i < 300; i++) store.readFromDatabase(1 + i % 100);   // warm up the JVM and the connections
        experiment1OneRace();
        experiment2ManyRaces();
        experiment3HotKey();
    }

    // Experiment 1: the one unlucky order of events, forced step by step with latches.
    private void experiment1OneRace() throws Exception {
        System.out.println("=== 1. One unlucky order of events (update the database, then delete the cache key) ===");
        long id = 1;
        store.reset(id);
        store.readFor(Strategy.UPDATE_THEN_DELETE, id, 0);                // warm the cache with price 1000
        redis.delete(MenuStore.key(id));                                  // the key expired or was deleted: the next reader misses
        CountDownLatch readerHasReadDb = new CountDownLatch(1), writerIsDone = new CountDownLatch(1);
        Thread reader = Thread.ofPlatform().start(() -> {
            Cached fresh = store.readFromDatabase(id);
            System.out.println("reader  : cache miss, read from the database " + fresh.encode() + ", now it pauses (a GC pause, a slow network)");
            readerHasReadDb.countDown();
            await(writerIsDone);
            redis.opsForValue().set(MenuStore.key(id), fresh.encode(), MenuStore.TTL);
            System.out.println("reader  : wakes up and writes " + fresh.encode() + " into the cache");
        });
        await(readerHasReadDb);
        store.changePrice(Strategy.UPDATE_THEN_DELETE, id, 1200);
        System.out.println("writer  : updated the database to 1200 and deleted the cache key");
        writerIsDone.countDown();
        reader.join();
        System.out.println("database: " + store.readFromDatabase(id).encode());
        System.out.println("cache   : " + store.readFromCache(id).encode() + "   <- stale");
        System.out.println("TTL of the key: " + redis.getExpire(MenuStore.key(id)) + " seconds, so the old price is served that long");
    }

    // Experiment 2: the same race, left to chance, 2,000 times per strategy.
    private void experiment2ManyRaces() throws Exception {
        System.out.println();
        System.out.println("=== 2. The same race left to chance: " + TRIALS + " rounds per strategy, the writer starts 0 to 3 ms after the reader ===");
        System.out.printf("%-22s %-12s %s%n", "strategy", "stale keys", "rounds");
        for (Strategy strategy : Strategy.values()) {
            AtomicInteger stale = new AtomicInteger();
            Semaphore limit = new Semaphore(32);   // 32 rounds at the same time
            List<Thread> rounds = new ArrayList<>();
            for (int id = 1; id <= TRIALS; id++) {
                final long itemId = id;
                store.reset(itemId);
                limit.acquire();
                rounds.add(Thread.ofVirtual().start(() -> {
                    try {
                        Thread reader = Thread.ofVirtual().start(() -> store.readFor(strategy, itemId, MAX_PAUSE_MICROS));
                        Thread writer = Thread.ofVirtual().start(() -> {
                            LockSupport.parkNanos(ThreadLocalRandom.current().nextLong(MAX_WRITER_DELAY_MICROS) * 1000);   // the writer comes a little earlier or later
                            store.changePrice(strategy, itemId, 1200);
                        });
                        reader.join();
                        writer.join();
                        Cached inCache = store.readFromCache(itemId);
                        if (inCache != null && inCache.version() < store.readFromDatabase(itemId).version()) stale.incrementAndGet();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        limit.release();
                    }
                }));
            }
            for (Thread t : rounds) t.join();
            System.out.printf("%-22s %-12d %d%n", strategy, stale.get(), TRIALS);
        }
    }

    // Experiment 3: one key that everybody reads, with and without a small copy of it inside each application instance.
    private void experiment3HotKey() throws Exception {
        System.out.println();
        System.out.println("=== 3. A hot key: 16 threads read the price of one item, 50,000 reads each ===");
        int threads = 16, readsPerThread = 50_000;
        store.reset(0);
        store.updatePrice(0, 35000);
        store.readFor(Strategy.VERSIONED_WRITE, 0, 0);

        long before = redisCommands();
        long redisMs = timeReads(threads, readsPerThread, () -> store.readFromCache(0));
        long redisCalls = redisCommands() - before;
        System.out.printf("Redis only          : %6d ms, %9d reads/s, Redis commands: %d%n", redisMs, (long) threads * readsPerThread * 1000 / redisMs, redisCalls);

        LocalCopy local = new LocalCopy(1000);
        before = redisCommands();
        long localMs = timeReads(threads, readsPerThread, () -> local.get(0, () -> store.readFromCache(0)));
        long localCalls = redisCommands() - before;
        System.out.printf("local copy + Redis  : %6d ms, %9d reads/s, Redis commands: %d (local copy lives 1 second)%n", localMs, (long) threads * readsPerThread * 1000 / localMs, localCalls);

        // How stale can the local copy be? Change the price, delete the Redis key, and poll the local copy until it shows the new price.
        store.changePrice(Strategy.UPDATE_THEN_DELETE, 0, 36000);
        long t0 = System.nanoTime();
        long seenAfterMs;
        while (true) {
            Cached c = local.get(0, () -> { Cached fromCache = store.readFromCache(0); return fromCache != null ? fromCache : store.readFor(Strategy.VERSIONED_WRITE, 0, 0); });
            if (c.price() == 36000) { seenAfterMs = (System.nanoTime() - t0) / 1_000_000; break; }
            Thread.sleep(5);
        }
        System.out.println("after the price changed to 36000 and the Redis key was deleted, the local copy showed the new price after " + seenAfterMs + " ms (limit: its 1 second life)");
    }

    private long timeReads(int threads, int readsPerThread, Runnable read) throws InterruptedException {
        List<Thread> all = new ArrayList<>();
        long t0 = System.nanoTime();
        for (int i = 0; i < threads; i++) all.add(Thread.ofPlatform().start(() -> { for (int n = 0; n < readsPerThread; n++) read.run(); }));
        for (Thread t : all) t.join();
        return Math.max(1, (System.nanoTime() - t0) / 1_000_000);
    }

    private long redisCommands() {
        // "total_commands_processed" of INFO; the INFO call itself is counted, which is 1 command, so it does not matter here.
        var info = redis.getConnectionFactory().getConnection().serverCommands().info("stats");
        return Long.parseLong(info.getProperty("total_commands_processed"));
    }

    private static void await(CountDownLatch latch) {
        try { latch.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    /** A tiny in-process copy with a time limit. In production you would use Caffeine; this keeps the demo free of extra libraries. */
    static final class LocalCopy {
        private record Entry(Cached value, long expiresAtNanos) {}
        private final ConcurrentHashMap<Long, Entry> map = new ConcurrentHashMap<>();
        private final long lifeNanos;

        LocalCopy(long lifeMs) { this.lifeNanos = lifeMs * 1_000_000; }

        Cached get(long id, java.util.function.Supplier<Cached> loader) {
            long now = System.nanoTime();
            Entry e = map.get(id);
            if (e != null && e.expiresAtNanos() > now) return e.value();
            Cached loaded = loader.get();
            if (loaded != null) map.put(id, new Entry(loaded, now + lifeNanos));
            return loaded;
        }
    }
}
