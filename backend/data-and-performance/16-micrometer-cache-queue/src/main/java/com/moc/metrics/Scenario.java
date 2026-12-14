package com.moc.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Runs the experiments and reads every number back through the real /actuator endpoints. */
@Component
public class Scenario implements ApplicationRunner {

    private static final String BASE = "http://localhost:8080/actuator";
    private static final Pattern VALUE = Pattern.compile("\"value\":\\s*([0-9.eE+-]+|\"NaN\")");

    private final MenuService menu;
    private final OrderQueue queue;
    private final MeterRegistry registry;
    private final RedisConnectionFactory redis;
    private final HttpClient http = HttpClient.newHttpClient();

    public Scenario(MenuService menu, OrderQueue queue, MeterRegistry registry, RedisConnectionFactory redis) {
        this.menu = menu;
        this.queue = queue;
        this.registry = registry;
        this.redis = redis;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try (var c = redis.getConnection()) { c.serverCommands().flushAll(); }

        System.out.println("=== 0. What the cache metric looks like (GET /actuator/metrics/cache.gets) ===");
        menu.byItem(1);
        System.out.println(get("/metrics/cache.gets"));
        System.out.println("\nThe same counters in the Prometheus text format (GET /actuator/prometheus), only the lines about cache.gets:");
        for (String line : get("/prometheus").split("\n")) {
            if (line.startsWith("cache_gets_total")) System.out.println(line);
        }

        System.out.println("\n=== 1. Hit rate of two caches under the same traffic: 20,000 lookups, 80% of them on 20 popular dishes out of 200 ===");
        lookups("menu-by-item", 20_000, false);
        lookups("menu-by-item-customer", 20_000, true);

        System.out.println("\n=== 2. A counter only goes up: the ratio since start hides a bad last minute ===");
        double hitsBefore = cacheCount("menu-by-item", "hit"), missesBefore = cacheCount("menu-by-item", "miss");
        System.out.printf("menu-by-item since start: %.0f hits, %.0f misses, hit rate %.1f%%%n", hitsBefore, missesBefore, 100 * hitsBefore / (hitsBefore + missesBefore));
        try (var c = redis.getConnection()) { c.serverCommands().flushAll(); }   // like a Redis restart or a deploy that changes the cache keys
        System.out.println("Redis was flushed. 1,000 more lookups:");
        lookups("menu-by-item", 1_000, false, false);
        double hitsAfter = cacheCount("menu-by-item", "hit"), missesAfter = cacheCount("menu-by-item", "miss");
        System.out.printf("since start:  hit rate %.1f%%%n", 100 * hitsAfter / (hitsAfter + missesAfter));
        double dh = hitsAfter - hitsBefore, dm = missesAfter - missesBefore;
        System.out.printf("last window (the difference of the two readings): %.0f hits, %.0f misses, hit rate %.1f%%%n", dh, dm, 100 * dh / (dh + dm));

        System.out.println("\n=== 3. Queue depth: orders come in at 300/s, one worker takes 200/s, for 10 seconds, then 4 workers take 400/s ===");
        queueExperiment();

        System.out.println("\n=== 4. A gauge on an object nobody else holds: Micrometer keeps only a weak reference ===");
        Gauge.builder("moc.temp.depth", new AtomicInteger(5), AtomicInteger::get).register(registry);
        System.out.println("right after registering: " + registry.get("moc.temp.depth").gauge().value());
        for (int i = 0; i < 5; i++) { System.gc(); Thread.sleep(100); }
        System.out.println("after garbage collection: " + registry.get("moc.temp.depth").gauge().value());

        System.out.println("\n=== 5. Tags with many values: tag by order id vs tag by status ===");
        int before = registry.getMeters().size();
        int linesBefore = get("/prometheus").split("\n").length;
        String[] statuses = {"NEW", "PAID", "DONE", "CANCELLED"};
        for (int i = 1; i <= 10_000; i++) {
            Counter.builder("moc.orders.by.status").tag("status", statuses[i % 4]).register(registry).increment();
        }
        int afterStatus = registry.getMeters().size();
        int linesStatus = get("/prometheus").split("\n").length;
        for (int i = 1; i <= 10_000; i++) {
            Counter.builder("moc.orders.by.id").tag("orderId", String.valueOf(i)).register(registry).increment();
        }
        int afterId = registry.getMeters().size();
        String text = get("/prometheus");
        System.out.printf("meters at the start: %d, prometheus lines: %d%n", before, linesBefore);
        System.out.printf("after 10,000 orders counted by status:   %d meters (+%d), %d lines%n", afterStatus, afterStatus - before, linesStatus);
        System.out.printf("after 10,000 orders counted by order id: %d meters (+%d), %d lines, %d KB of text%n", afterId, afterId - afterStatus, text.split("\n").length, text.length() / 1024);
    }

    private void lookups(String cache, int n, boolean perCustomer) {
        lookups(cache, n, perCustomer, true);
    }

    private void lookups(String cache, int n, boolean perCustomer, boolean report) {
        Random random = new Random(42);
        double loadsBefore = registry.get("moc.menu.loads").counter().count();
        for (int i = 0; i < n; i++) {
            int item = random.nextInt(100) < 80 ? random.nextInt(20) : random.nextInt(200);
            if (perCustomer) menu.byItemAndCustomer(item, random.nextInt(2000)); else menu.byItem(item);
        }
        if (!report) return;
        double hit = cacheCount(cache, "hit"), miss = cacheCount(cache, "miss");
        double loads = registry.get("moc.menu.loads").counter().count() - loadsBefore;
        System.out.printf("%-22s hit %.0f, miss %.0f, hit rate %.1f%%   (our own counter of real loads: %.0f)%n", cache, hit, miss, 100 * hit / (hit + miss), loads);
    }

    private void queueExperiment() throws Exception {
        ScheduledExecutorService producer = Executors.newSingleThreadScheduledExecutor();
        ScheduledExecutorService consumer = Executors.newSingleThreadScheduledExecutor();
        AtomicInteger id = new AtomicInteger();
        var p = producer.scheduleAtFixedRate(() -> { for (int i = 0; i < 3; i++) queue.offer(id.incrementAndGet()); }, 0, 10, TimeUnit.MILLISECONDS);
        var c = consumer.scheduleAtFixedRate(() -> { for (int i = 0; i < 2; i++) queue.processOne(); }, 0, 10, TimeUnit.MILLISECONDS);
        for (int s = 1; s <= 10; s++) {
            Thread.sleep(1000);
            System.out.printf("t=%2ds  depth %s%n", s, metricValue("/metrics/moc.queue.depth"));
        }
        p.cancel(false);
        c.cancel(false);
        var c2 = consumer.scheduleAtFixedRate(() -> { for (int i = 0; i < 4; i++) queue.processOne(); }, 0, 10, TimeUnit.MILLISECONDS);
        for (int s = 1; s <= 4; s++) {
            Thread.sleep(1000);
            System.out.printf("drain +%ds  depth %s%n", s, metricValue("/metrics/moc.queue.depth"));
            if (queue.depth() == 0) break;
        }
        c2.cancel(false);
        producer.shutdownNow();
        consumer.shutdownNow();
        String timer = get("/metrics/moc.queue.wait");
        System.out.printf("orders taken: %s, longest wait: %s seconds%n", firstValue(timer, "COUNT"), firstValue(timer, "MAX"));
    }

    private double cacheCount(String cache, String result) {
        return Double.parseDouble(metricValue("/metrics/cache.gets?tag=cache:" + cache + "&tag=result:" + result));
    }

    private String metricValue(String path) {
        Matcher m = VALUE.matcher(get(path));
        return m.find() ? m.group(1).replace("\"", "") : "n/a";
    }

    private String firstValue(String json, String statistic) {
        Matcher m = Pattern.compile("\"statistic\":\\s*\"" + statistic + "\",\\s*\"value\":\\s*([0-9.eE+-]+)").matcher(json.replaceAll("\\s+", ""));
        return m.find() ? m.group(1) : "n/a";
    }

    private String get(String path) {
        try {
            return http.send(HttpRequest.newBuilder(URI.create(BASE + path)).build(), HttpResponse.BodyHandlers.ofString()).body();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
