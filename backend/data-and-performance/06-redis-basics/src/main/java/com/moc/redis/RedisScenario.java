package com.moc.redis;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/** Calls Redis from Java with StringRedisTemplate, then lets 100 customers buy 10 flans at the same time. Only runs with the profile "scenario". */
@Component
@Profile("scenario")
class RedisScenario implements ApplicationRunner {

    private static final String STOCK_KEY = "flan:stock";
    private static final int FLAN_COUNT = 10;
    private static final int CUSTOMER_COUNT = 100;

    private final StringRedisTemplate redis;

    RedisScenario(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("=== 1. SET and GET from Java, with a time to live of 2 seconds ===");
        redis.opsForValue().set("cart:lan", "2 cups of milk coffee", Duration.ofSeconds(2));
        System.out.println("right after SET  : " + redis.opsForValue().get("cart:lan"));
        System.out.println("TTL left (seconds): " + redis.getExpire("cart:lan"));
        Thread.sleep(2500);
        System.out.println("after 2.5 seconds: " + redis.opsForValue().get("cart:lan"));
        System.out.println();

        System.out.printf("=== 2. %d customers each buy 1, the stock has %d (3 rounds after one warm-up round) ===%n", CUSTOMER_COUNT, FLAN_COUNT);
        System.out.printf("%-34s %10s %9s %8s %9s%n", "Strategy", "success", "sold out", "stock", "time");
        runStrategy("read then write (GET, SET)", this::buyByReadThenWrite);   // warm-up round, not printed
        runStrategy("DECR", this::buyByDecr);
        for (int round = 1; round <= 3; round++) {
            System.out.println(runStrategy("read then write (GET, SET) (" + round + ")", this::buyByReadThenWrite));
            System.out.println(runStrategy("DECR (" + round + ")", this::buyByDecr));
        }
    }

    /** Read the stock and, if any is left, write back the decremented number: the "read, compute in Java, write" style that the previous part showed overselling. */
    private boolean buyByReadThenWrite() {
        int left = Integer.parseInt(redis.opsForValue().get(STOCK_KEY));
        if (left <= 0) return false;
        redis.opsForValue().set(STOCK_KEY, String.valueOf(left - 1));
        return true;
    }

    /** DECR subtracts one and returns the remaining number, in a single command. If it goes negative, give it back. */
    private boolean buyByDecr() {
        Long remaining = redis.opsForValue().decrement(STOCK_KEY);
        if (remaining != null && remaining >= 0) return true;
        redis.opsForValue().increment(STOCK_KEY);   // we subtracted too much, give it back
        return false;
    }

    private String runStrategy(String label, java.util.function.Supplier<Boolean> buy) throws Exception {
        redis.opsForValue().set(STOCK_KEY, String.valueOf(FLAN_COUNT));
        ExecutorService pool = Executors.newFixedThreadPool(CUSTOMER_COUNT);
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < CUSTOMER_COUNT; i++) {
            tasks.add(pool.submit(() -> {
                startSignal.await();   // all 100 threads wait together, then run together
                return buy.get();
            }));
        }
        long startedAt = System.nanoTime();
        startSignal.countDown();
        int success = 0;
        for (Future<Boolean> f : tasks) if (f.get()) success++;
        long ms = (System.nanoTime() - startedAt) / 1_000_000;
        pool.shutdown();
        String finalStock = redis.opsForValue().get(STOCK_KEY);
        return String.format("%-34s %10d %9d %8s %6d ms", label, success, CUSTOMER_COUNT - success, finalStock, ms);
    }
}
