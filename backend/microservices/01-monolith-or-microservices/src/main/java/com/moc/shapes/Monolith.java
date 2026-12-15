package com.moc.shapes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Shape A: one process, one database. POST /orders?item=1&amount=35000
 * Order, inventory and payment are three steps inside ONE database transaction.
 */
public final class Monolith {
    public static void main(String[] args) throws Exception {
        Db db = Db.connectWithRetry("shop", 4);
        db.execute("CREATE TABLE IF NOT EXISTS stock (item_id int PRIMARY KEY, quantity int NOT NULL)");
        db.execute("CREATE TABLE IF NOT EXISTS orders (id serial PRIMARY KEY, item_id int, amount bigint, status text)");
        db.execute("CREATE TABLE IF NOT EXISTS payments (order_id int, amount bigint)");
        db.execute("INSERT INTO stock VALUES (1, 1000000) ON CONFLICT DO NOTHING");

        var server = Http.start(8080);
        server.createContext("/orders", ex -> {
            var q = Http.query(ex);
            int item = Integer.parseInt(q.get("item"));
            long amount = Long.parseLong(q.get("amount"));
            Connection c = null;
            try {
                c = db.take();
                c.setAutoCommit(false);
                int orderId = insertOrder(c, item, amount);
                if (!reserveStock(c, item)) {
                    c.rollback();
                    Http.reply(ex, 409, "out of stock");
                } else if (amount == Http.DECLINED_AMOUNT) {
                    c.rollback(); // the order row and the stock change disappear together
                    Http.reply(ex, 402, "payment declined");
                } else {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO payments VALUES (?, ?)")) {
                        ps.setInt(1, orderId);
                        ps.setLong(2, amount);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement("UPDATE orders SET status = 'PAID' WHERE id = ?")) {
                        ps.setInt(1, orderId);
                        ps.executeUpdate();
                    }
                    c.commit();
                    Http.reply(ex, 201, "order " + orderId + " paid");
                }
            } catch (Exception e) {
                try {
                    if (c != null) c.rollback();
                } catch (java.sql.SQLException ignored) {
                    // the original error is the one worth reporting
                }
                Http.reply(ex, 500, e.toString());
            } finally {
                if (c != null) db.giveBack(c);
            }
        });
        System.out.println("monolith listening on 8080");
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

    private static boolean reserveStock(Connection c, int item) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE stock SET quantity = quantity - 1 WHERE item_id = ? AND quantity > 0")) {
            ps.setInt(1, item);
            return ps.executeUpdate() == 1;
        }
    }
}
