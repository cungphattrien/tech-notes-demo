package com.moc.shapes;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Duration;
import java.util.Arrays;

/**
 * The same client for both shapes: java Bench monolith http://monolith:8080
 *                                  java Bench split    http://order:8081
 * 1) latency of 2000 good orders, one at a time  2) 100 orders whose payment is declined.
 */
public final class Bench {
    public static void main(String[] args) throws Exception {
        boolean split = args[0].equals("split");
        String base = args[1];
        // Where each table lives in each shape
        String stockDb = split ? "inventory_db" : "shop";
        String orderDb = split ? "order_db" : "shop";
        String payDb = split ? "payment_db" : "shop";

        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        waitUntilHealthy(http, base);
        reset(stockDb, orderDb, payDb);

        for (int i = 0; i < 200; i++) post(http, base, 35_000);   // warm-up, not measured

        int n = 2000;
        long[] nanos = new long[n];
        for (int i = 0; i < n; i++) {
            long t0 = System.nanoTime();
            int status = post(http, base, 35_000);
            nanos[i] = System.nanoTime() - t0;
            if (status != 201) throw new IllegalStateException("expected 201, got " + status);
        }
        Arrays.sort(nanos);
        System.out.printf("[%s] %d good orders, one at a time: p50 %.2f ms, p95 %.2f ms, p99 %.2f ms%n",
                args[0], n, ms(nanos, 0.50), ms(nanos, 0.95), ms(nanos, 0.99));

        reset(stockDb, orderDb, payDb);
        int before = scalar(stockDb, "SELECT quantity FROM stock WHERE item_id = 1");
        int declined = 0;
        for (int i = 0; i < 100; i++) {
            if (post(http, base, Http.DECLINED_AMOUNT) == 402) declined++;
        }
        int after = scalar(stockDb, "SELECT quantity FROM stock WHERE item_id = 1");
        System.out.printf("[%s] 100 orders with a declined payment: %d answered 402%n", args[0], declined);
        System.out.printf("[%s]   stock before %d, after %d, so %d units are held for orders that were never paid%n",
                args[0], before, after, before - after);
        System.out.printf("[%s]   rows in orders: %d (FAILED: %d), rows in payments: %d%n", args[0],
                scalar(orderDb, "SELECT count(*) FROM orders"),
                scalar(orderDb, "SELECT count(*) FROM orders WHERE status = 'FAILED'"),
                scalar(payDb, "SELECT count(*) FROM payments"));
    }

    private static double ms(long[] sorted, double p) {
        return sorted[(int) Math.min(sorted.length - 1, Math.floor(p * sorted.length))] / 1_000_000.0;
    }

    private static int post(HttpClient http, String base, long amount) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(base + "/orders?item=1&amount=" + amount))
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        return http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private static void waitUntilHealthy(HttpClient http, String base) throws Exception {
        for (int i = 0; i < 60; i++) {
            try {
                var r = HttpRequest.newBuilder(URI.create(base + "/health")).build();
                if (http.send(r, HttpResponse.BodyHandlers.discarding()).statusCode() == 200) return;
            } catch (Exception ignored) {
                // not up yet
            }
            Thread.sleep(1000);
        }
        throw new IllegalStateException(base + " never became healthy");
    }

    private static void reset(String stockDb, String orderDb, String payDb) throws Exception {
        run(stockDb, "UPDATE stock SET quantity = 1000000");
        run(orderDb, "TRUNCATE orders RESTART IDENTITY");
        run(payDb, "TRUNCATE payments");
    }

    private static void run(String database, String sql) throws Exception {
        Db db = new Db(database, 1);
        db.execute(sql);
    }

    private static int scalar(String database, String sql) throws Exception {
        Db db = new Db(database, 1);
        Connection c = db.take();
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
