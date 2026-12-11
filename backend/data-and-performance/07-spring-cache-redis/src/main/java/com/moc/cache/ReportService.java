package com.moc.cache;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** The "top 3 items per month" report: a real query over 2 million orders, and the ways of putting a cache on top of it. */
@Service
public class ReportService {

    private final JdbcClient jdbc;

    /** Counts how many times the query really runs against PostgreSQL. */
    private final AtomicInteger queryCounter = new AtomicInteger();

    /** Read the counter through a method (not the field directly): this bean is a proxy because of @Cacheable, and the proxy's field is not the field of the original object. */
    public int queryCount() {
        return queryCounter.get();
    }

    ReportService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** No cache: always runs the query. */
    TopItems uncached(String month) {
        return runQuery(month);
    }

    /** A normal cache, lives 60 seconds. The key is the month parameter, for example "2026-06". */
    @Cacheable(cacheNames = "top-items", key = "#month")
    public TopItems topItems(String month) {
        return runQuery(month);
    }

    /** A cache that expires after 2 seconds, no lock: when many threads see the empty cache they all run the query. */
    @Cacheable(cacheNames = "top-items-fast", key = "#month")
    public TopItems topItemsFastExpiry(String month) {
        return runQuery(month);
    }

    /** Like the above but with sync = true: only one thread runs the query, the others wait for its result. */
    @Cacheable(cacheNames = "top-items-sync", key = "#month", sync = true)
    public TopItems topItemsSync(String month) {
        return runQuery(month);
    }

    /** Like topItemsSync but with a locking cache manager (the locking writer of Spring Data Redis). */
    @Cacheable(cacheNames = "top-items-sync-locking", cacheManager = "lockingCacheManager", key = "#month", sync = true)
    public TopItems topItemsSyncLocking(String month) {
        return runQuery(month);
    }

    /** A cache refreshed periodically before it expires: users only read and never wait for the query. */
    @Cacheable(cacheNames = "top-items-refresh", key = "#month")
    public TopItems topItemsRefreshed(String month) {
        return runQuery(month);
    }

    /** @CachePut always runs the query and then overwrites the cache with the result (resetting the time to live). Used to refresh before expiry. */
    @CachePut(cacheNames = "top-items-refresh", key = "#month")
    public TopItems refresh(String month) {
        return runQuery(month);
    }

    /** Calls a @Cacheable method from this very class: the cache does NOT work, because the call does not go through the Spring proxy. */
    TopItems callFromInside(String month) {
        return topItems(month);
    }

    /** Removes the cached result of one month (used when the source data changes). */
    @CacheEvict(cacheNames = "top-items", key = "#month")
    public void evictCache(String month) {
    }

    private TopItems runQuery(String month) {
        queryCounter.incrementAndGet();
        LocalDate from = LocalDate.parse(month + "-01");
        List<TopItems.SoldItem> list = jdbc.sql("""
                        SELECT m.name AS name, sum(l.quantity) AS cups
                        FROM orders o
                        JOIN order_lines l ON l.order_id = o.id
                        JOIN menu_items m ON m.id = l.menu_item_id
                        WHERE o.created_at >= :from AND o.created_at < :to AND o.status <> 'CANCELLED'
                        GROUP BY m.name
                        ORDER BY cups DESC, m.name
                        LIMIT 3""")
                .param("from", from.atStartOfDay())
                .param("to", from.plusMonths(1).atStartOfDay())
                .query((rs, i) -> new TopItems.SoldItem(rs.getString("name"), rs.getLong("cups")))
                .list();
        return new TopItems(month, new ArrayList<>(list));
    }
}
