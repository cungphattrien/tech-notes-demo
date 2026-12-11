package com.moc.cache;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/** Four experiments about the cache of the top-items report. Only runs with the profile "scenario". */
@Component
@Profile("scenario")
class CacheScenario implements ApplicationRunner {

    private final ReportService report;
    private final CacheManager cacheManager;
    private final CacheManager lockingCacheManager;
    private final StringRedisTemplate redis;
    private final JdbcClient jdbc;

    CacheScenario(ReportService report, CacheManager cacheManager, @org.springframework.beans.factory.annotation.Qualifier("lockingCacheManager") CacheManager lockingCacheManager, StringRedisTemplate redis, JdbcClient jdbc) {
        this.report = report;
        this.cacheManager = cacheManager;
        this.lockingCacheManager = lockingCacheManager;
        this.redis = redis;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        jdbc.sql("DELETE FROM order_lines WHERE order_id IN (SELECT id FROM orders WHERE customer_name = 'Cache test customer')").update();
        jdbc.sql("DELETE FROM orders WHERE customer_name = 'Cache test customer'").update();
        for (String name : new String[] {"top-items", "top-items-fast", "top-items-sync", "top-items-refresh"}) cacheManager.getCache(name).clear();
        lockingCacheManager.getCache("top-items-sync-locking").clear();
        for (int i = 0; i < 3; i++) report.uncached("2026-03");   // warm up the JVM, the connections and the PostgreSQL buffer cache

        experiment1MissAndHit();
        experiment2StaleData();
        experiment3CallFromInside();
        experiment4Stampede();
    }

    private void experiment1MissAndHit() {
        System.out.println("=== 1. Top 3 items report for June 2026: the first time and the next times ===");
        for (int attempt = 1; attempt <= 4; attempt++) {
            int before = report.queryCount();
            long t0 = System.nanoTime();
            TopItems result = report.topItems("2026-06");
            double ms = (System.nanoTime() - t0) / 1e6;
            System.out.printf("attempt %d: %7.1f ms, PostgreSQL queries: %d, result: %s%n",
                    attempt, ms, report.queryCount() - before, result.items());
        }
        Set<String> keys = redis.keys("top-items*");
        System.out.println("keys in Redis: " + keys);
        System.out.println("remaining TTL of top-items::2026-06: " + redis.getExpire("top-items::2026-06") + " seconds");
        System.out.println();
    }

    private void experiment2StaleData() {
        System.out.println("=== 2. The data changes but the cache does not ===");
        System.out.println("before adding orders : " + report.topItems("2026-06").items());
        jdbc.sql("INSERT INTO orders (customer_name, status, created_at) SELECT 'Cache test customer', 'DONE', TIMESTAMP '2026-06-15 10:00' FROM generate_series(1, 2000)").update();
        jdbc.sql("""
                INSERT INTO order_lines (order_id, menu_item_id, quantity, unit_price)
                SELECT o.id, m.id, 20, m.price FROM orders o, menu_items m
                WHERE o.customer_name = 'Cache test customer' AND m.name = 'Peach tea'""").update();
        System.out.println("added 2,000 orders, each with 20 cups of Peach tea (June)");
        System.out.println("read again via cache : " + report.topItems("2026-06").items());
        report.evictCache("2026-06");
        System.out.println("after @CacheEvict    : " + report.topItems("2026-06").items());
        jdbc.sql("DELETE FROM order_lines WHERE order_id IN (SELECT id FROM orders WHERE customer_name = 'Cache test customer')").update();
        jdbc.sql("DELETE FROM orders WHERE customer_name = 'Cache test customer'").update();
        report.evictCache("2026-06");
        System.out.println();
    }

    private void experiment3CallFromInside() {
        System.out.println("=== 3. Calling a @Cacheable method from the same class ===");
        for (int attempt = 1; attempt <= 2; attempt++) {
            int before = report.queryCount();
            long t0 = System.nanoTime();
            report.callFromInside("2026-07");
            double ms = (System.nanoTime() - t0) / 1e6;
            System.out.printf("attempt %d: %7.1f ms, PostgreSQL queries: %d%n", attempt, ms, report.queryCount() - before);
        }
        System.out.println();
    }

    private void experiment4Stampede() throws Exception {
        System.out.println("=== 4. The cache has just expired when 100 people ask at once (3 rounds per way; the TTL of these caches is 2 seconds) ===");
        System.out.printf("%-34s %20s %10s%n", "Way (round)", "PostgreSQL queries", "time");
        for (int round = 1; round <= 3; round++) {
            System.out.println(stampede("no lock (" + round + ")", report::topItemsFastExpiry, "top-items-fast", cacheManager, false));
            System.out.println(stampede("sync = true (" + round + ")", report::topItemsSync, "top-items-sync", cacheManager, false));
            System.out.println(stampede("sync = true + locking writer (" + round + ")", report::topItemsSyncLocking, "top-items-sync-locking", lockingCacheManager, false));
            System.out.println(stampede("refresh before expiry (" + round + ")", report::topItemsRefreshed, "top-items-refresh", cacheManager, true));
        }
    }

    /**
     * Fill the cache, wait for it to expire (or, with refreshing = true, wait while refreshing every second with @CachePut), then let 100 threads
     * ask at once. Returns the number of PostgreSQL queries caused by those 100 requests and the time it took.
     */
    private String stampede(String name, Function<String, TopItems> call, String cacheName, CacheManager manager, boolean refreshing) throws Exception {
        manager.getCache(cacheName).clear();
        call.apply("2026-06");                 // fill the cache
        if (refreshing) {
            for (int i = 0; i < 3; i++) {     // 3 times, once per second: the cache never expires
                Thread.sleep(1000);
                report.refresh("2026-06");
            }
        } else {
            Thread.sleep(2500);                // wait for the cache to expire (TTL 2 seconds)
        }
        int before = report.queryCount();
        ExecutorService pool = Executors.newFixedThreadPool(100);
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<TopItems>> tasks = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            tasks.add(pool.submit(() -> {
                startSignal.await();
                return call.apply("2026-06");
            }));
        }
        long t0 = System.nanoTime();
        startSignal.countDown();
        try {
            for (Future<TopItems> f : tasks) f.get();
        } finally {
            pool.shutdown();
        }
        long ms = (System.nanoTime() - t0) / 1_000_000;
        return String.format("%-34s %20d %7d ms", name, report.queryCount() - before, ms);
    }
}
