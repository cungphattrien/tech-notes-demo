package com.moc.hikari;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Five experiments about HikariCP. Only runs with the profile "scenario". Every experiment creates its own pool so the configuration is easy to change. */
@Component
@Profile("scenario")
class HikariLab implements ApplicationRunner {

    /** A CPU-heavy database query: count the numbers divisible by 7 among 600,000 numbers. */
    private static final String SQL_CPU_HEAVY = "SELECT count(*) FROM generate_series(1, 600000) g WHERE g % 7 = 0";
    /** A query that mostly waits and uses no CPU (like waiting for a lock or a slow disk). */
    private static final String SQL_WAITING = "SELECT pg_sleep(0.02)";

    private final DataSource defaultDataSource;
    private final String url;
    private final String user;
    private final String password;

    HikariLab(DataSource defaultDataSource,
                   @Value("${spring.datasource.url}") String url,
                   @Value("${spring.datasource.username}") String user,
                   @Value("${spring.datasource.password}") String password) {
        this.defaultDataSource = defaultDataSource;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        experiment1DefaultConfig();
        experiment2PoolSize();
        experiment3OutOfConnections();
        experiment4ConnectionLeak();
        experiment5ExceedMaxConnections();
    }

    // 1. Which default configuration does the pool created by Spring Boot have?
    private void experiment1DefaultConfig() throws Exception {
        System.out.println("=== 1. Default configuration of the pool Spring Boot creates ===");
        HikariDataSource ds = (HikariDataSource) defaultDataSource;
        System.out.println("pool type          : " + ds.getClass().getSimpleName());
        System.out.println("maximumPoolSize    : " + ds.getMaximumPoolSize());
        System.out.println("minimumIdle        : " + ds.getMinimumIdle() + "  (-1: not set, the pool keeps maximumPoolSize connections)");
        System.out.println("connectionTimeout  : " + ds.getConnectionTimeout() + " ms");
        System.out.println("idleTimeout        : " + ds.getIdleTimeout() + " ms");
        System.out.println("maxLifetime        : " + ds.getMaxLifetime() + " ms");
        try (Connection c = ds.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SHOW max_connections")) {
            rs.next();
            System.out.println("PostgreSQL max_connections: " + rs.getString(1));
        }
        System.out.println();
    }

    // 2. Is a bigger pool always faster?
    private void experiment2PoolSize() throws Exception {
        System.out.println("=== 2. 400 queries, 100 threads at the same time, changing the pool size ===");
        int[] poolSizes = {1, 2, 4, 8, 16, 32, 64};
        for (String[] kind : new String[][] {{"CPU-heavy", SQL_CPU_HEAVY}, {"mostly waiting (20 ms)", SQL_WAITING}}) {
            try (HikariDataSource warmUp = createPool(8, 5000, 0)) {   // warm-up round, not printed
                runQueries(warmUp, 100, 100, kind[1]);
            }
            System.out.println("-- Query " + kind[0]);
            System.out.printf("%-10s %12s %16s%n", "pool", "time", "queries/second");
            for (int size : poolSizes) {
                try (HikariDataSource ds = createPool(size, 30000, 0)) {
                    waitForFullPool(ds, size);   // the pool opens connections one by one; wait until it is full, then measure
                    Outcome outcome = runQueries(ds, 400, 100, kind[1]);
                    System.out.printf("%-10d %9d ms %16.0f%n", size, outcome.ms, 400 * 1000.0 / outcome.ms);
                }
            }
        }
        System.out.println();
    }

    // 3. When the pool runs out of connections, what error does the one who comes later get after waiting?
    private void experiment3OutOfConnections() throws Exception {
        System.out.println("=== 3. Pool of 2 connections, connectionTimeout 500 ms, 10 requests each holding a connection for 300 ms ===");
        try (HikariDataSource ds = createPool(2, 500, 0)) {
            waitForFullPool(ds, 2);
            Outcome outcome = runQueries(ds, 10, 10, "SELECT pg_sleep(0.3)");
            System.out.println("succeeded: " + outcome.succeeded + ", failed: " + outcome.errors);
            System.out.println("error message: " + outcome.sampleError);
        }
        System.out.println();
    }

    // 4. Holding a connection too long: what does leakDetectionThreshold say?
    private void experiment4ConnectionLeak() throws Exception {
        System.out.println("=== 4. Hold a connection for 3 seconds while leakDetectionThreshold is 2 seconds ===");
        try (HikariDataSource ds = createPool(2, 5000, 2000)) {
            try (Connection c = ds.getConnection()) {
                Thread.sleep(3000);   // pretend to call a slow external service while holding the connection
            }
        }
        System.out.println();
    }

    // 5. A pool bigger than the number of connections PostgreSQL allows
    private void experiment5ExceedMaxConnections() throws Exception {
        System.out.println("=== 5. Pool of 150 connections, 150 requests each holding a connection for 1 second, PostgreSQL allows 100 ===");
        try (HikariDataSource ds = createPool(150, 3000, 0)) {
            Outcome outcome = runQueries(ds, 150, 150, "SELECT pg_sleep(1)");
            System.out.println("succeeded: " + outcome.succeeded + ", failed: " + outcome.errors);
            System.out.println("HikariCP error message: " + outcome.sampleError);
        }
        // Hikari only reports "timed out". Open connections with plain JDBC to see how PostgreSQL refuses.
        List<Connection> held = new ArrayList<>();
        String refusal = null;
        for (int i = 0; i < 150 && refusal == null; i++) {
            try {
                held.add(java.sql.DriverManager.getConnection(url, user, password));
            } catch (Exception e) {
                refusal = e.getMessage();
            }
        }
        System.out.println("Plain JDBC opened " + held.size() + " connections and was then refused: " + refusal);
        for (Connection c : held) c.close();
    }

    /** Wait until the pool has opened the configured number of connections (at most 20 seconds). */
    private static void waitForFullPool(HikariDataSource ds, int connectionCount) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 20000;
        while (ds.getHikariPoolMXBean().getTotalConnections() < connectionCount && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
    }

    private HikariDataSource createPool(int maxSize, long timeoutMs, long leakMs) {
        HikariConfig c = new HikariConfig();
        c.setJdbcUrl(url);
        c.setUsername(user);
        c.setPassword(password);
        c.setMaximumPoolSize(maxSize);
        c.setMinimumIdle(maxSize);
        c.setConnectionTimeout(timeoutMs);
        if (leakMs > 0) c.setLeakDetectionThreshold(leakMs);
        c.setPoolName("lab-" + maxSize);
        return new HikariDataSource(c);
    }

    private record Outcome(long ms, int succeeded, int errors, String sampleError) {}

    /** Run taskCount queries with threadCount threads; each query takes a connection from the pool. */
    private Outcome runQueries(HikariDataSource ds, int taskCount, int threadCount, String sql) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<String>> tasks = new ArrayList<>();
        for (int i = 0; i < taskCount; i++) {
            tasks.add(pool.submit(() -> {
                startSignal.await();
                try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
                    s.execute(sql);
                    return null;
                } catch (Exception e) {
                    return e.getMessage();
                }
            }));
        }
        long startedAt = System.nanoTime();
        startSignal.countDown();
        int succeeded = 0, errors = 0;
        String sampleError = null;
        for (Future<String> f : tasks) {
            String result = f.get();
            if (result == null) succeeded++;
            else {
                errors++;
                if (sampleError == null) sampleError = result.lines().findFirst().orElse(result);
            }
        }
        long ms = (System.nanoTime() - startedAt) / 1_000_000;
        pool.shutdown();
        return new Outcome(ms, succeeded, errors, sampleError);
    }
}
