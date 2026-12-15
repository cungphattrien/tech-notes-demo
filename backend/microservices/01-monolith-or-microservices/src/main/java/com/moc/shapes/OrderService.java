package com.moc.shapes;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.Duration;

/**
 * Shape B, service 1 of 3: owns the orders table and calls the other two over HTTP.
 * POST /orders?item=1&amount=35000
 * There is no distributed transaction here, and (on purpose, for this episode) no compensation.
 */
public final class OrderService {
    public static void main(String[] args) throws Exception {
        String inventory = System.getenv().getOrDefault("INVENTORY_URL", "http://localhost:8082");
        String payment = System.getenv().getOrDefault("PAYMENT_URL", "http://localhost:8083");
        Db db = Db.connectWithRetry("order_db", 4);
        db.execute("CREATE TABLE IF NOT EXISTS orders (id serial PRIMARY KEY, item_id int, amount bigint, status text)");
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();

        var server = Http.start(8081);
        server.createContext("/orders", ex -> {
            var q = Http.query(ex);
            int item = Integer.parseInt(q.get("item"));
            long amount = Long.parseLong(q.get("amount"));
            Connection c = db.take();
            try {
                int orderId = insertOrder(c, item, amount);

                int stockStatus = post(http, inventory + "/reserve?item=" + item);
                if (stockStatus != 200) {
                    setStatus(c, orderId, "FAILED");
                    Http.reply(ex, 409, "out of stock");
                    return;
                }
                int payStatus = post(http, payment + "/charge?order=" + orderId + "&amount=" + amount);
                if (payStatus != 200) {
                    // The stock was already reserved and committed by the inventory service.
                    setStatus(c, orderId, "FAILED");
                    Http.reply(ex, 402, "payment declined");
                    return;
                }
                setStatus(c, orderId, "PAID");
                Http.reply(ex, 201, "order " + orderId + " paid");
            } catch (Exception e) {
                Http.reply(ex, 500, e.toString());
            } finally {
                db.giveBack(c);
            }
        });
        System.out.println("order listening on 8081");
    }

    private static int post(HttpClient http, String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private static int insertOrder(Connection c, int item, long amount) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO orders (item_id, amount, status) VALUES (?, ?, 'NEW') RETURNING id")) {
            ps.setInt(1, item);
            ps.setLong(2, amount);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void setStatus(Connection c, int orderId, String status) throws Exception {
        try (PreparedStatement ps = c.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }
}
