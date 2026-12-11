package com.moc.flashsale;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/**
 * Lets 100 customers order 1 flan at the same time, tries every way of selling, prints the results. Only runs with the profile "scenario".
 * There is one warm-up round that is not printed (so the JVM and Hibernate warm up), then each scenario runs 3 rounds.
 */
@Component
@Profile("scenario")
class SaleScenario implements ApplicationRunner {

    private static final int CUSTOMER_COUNT = 100;
    private static final int ROUNDS = 3;

    private final SaleService saleService;
    private final JdbcClient jdbc;

    SaleScenario(SaleService saleService, JdbcClient jdbc) {
        this.saleService = saleService;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Map<String, Function<String, SaleService.Result>> strategies = new LinkedHashMap<>();
        strategies.put("1. no lock", saleService::sellWithoutLock);
        strategies.put("2. pessimistic lock", saleService::sellWithPessimisticLock);
        strategies.put("3. optimistic lock", saleService::sellWithOptimisticLock);
        strategies.put("4. conditional UPDATE", saleService::sellWithAtomicUpdate);

        for (var strategy : strategies.entrySet()) {   // warm-up round, not printed
            runStrategy(strategy.getKey(), 10, strategy.getValue());
        }
        for (int flanCount : new int[] {10, 100}) {
            System.out.printf("%n=== Stock has %d flans, %d customers each order 1 (default Hikari connection pool: 10) ===%n", flanCount, CUSTOMER_COUNT);
            System.out.printf("%-26s %10s %8s %8s %8s %8s %8s %10s%n",
                    "Strategy (round)", "success", "sold out", "gave up", "orders", "stock", "oversold", "time");
            for (int round = 1; round <= ROUNDS; round++) {
                for (var strategy : strategies.entrySet()) {
                    System.out.println(runStrategy(strategy.getKey() + " (" + round + ")", flanCount, strategy.getValue()));
                }
            }
        }
    }

    /** Put the stock back to flanCount, let 100 threads run one way of selling at once, then return one result line. */
    private String runStrategy(String label, int flanCount, Function<String, SaleService.Result> strategy) throws Exception {
        jdbc.sql("TRUNCATE sale_orders").update();
        jdbc.sql("UPDATE stock SET quantity = :n, version = 0").param("n", flanCount).update();
        saleService.retryCount.set(0);

        ExecutorService pool = Executors.newFixedThreadPool(CUSTOMER_COUNT);
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<SaleService.Result>> tasks = new ArrayList<>();
        for (int i = 1; i <= CUSTOMER_COUNT; i++) {
            String customer = "Customer " + i;
            tasks.add(pool.submit(() -> {
                startSignal.await();   // all 100 threads wait together, then run together
                return strategy.apply(customer);
            }));
        }
        long startedAt = System.nanoTime();
        startSignal.countDown();
        int success = 0, soldOut = 0, gaveUp = 0;
        for (Future<SaleService.Result> f : tasks) {
            switch (f.get()) {
                case SUCCESS -> success++;
                case SOLD_OUT -> soldOut++;
                case GAVE_UP -> gaveUp++;
            }
        }
        long ms = (System.nanoTime() - startedAt) / 1_000_000;
        pool.shutdown();

        int orderCount = jdbc.sql("SELECT count(*) FROM sale_orders").query(Integer.class).single();
        int finalStock = jdbc.sql("SELECT quantity FROM stock").query(Integer.class).single();
        String retryNote = label.startsWith("3") ? "   (retried " + saleService.retryCount.get() + " times)" : "";
        return String.format("%-26s %10d %8d %8d %8d %8d %8d %7d ms%s",
                label, success, soldOut, gaveUp, orderCount, finalStock, Math.max(0, orderCount - flanCount), ms, retryNote);
    }
}
