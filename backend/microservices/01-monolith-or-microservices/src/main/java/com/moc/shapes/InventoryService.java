package com.moc.shapes;

import java.sql.Connection;
import java.sql.PreparedStatement;

/** Shape B, service 2 of 3: owns the stock table in its own database. POST /reserve?item=1 */
public final class InventoryService {
    public static void main(String[] args) throws Exception {
        Db db = Db.connectWithRetry("inventory_db", 4);
        db.execute("CREATE TABLE IF NOT EXISTS stock (item_id int PRIMARY KEY, quantity int NOT NULL)");
        db.execute("INSERT INTO stock VALUES (1, 1000000) ON CONFLICT DO NOTHING");

        var server = Http.start(8082);
        server.createContext("/reserve", ex -> {
            int item = Integer.parseInt(Http.query(ex).get("item"));
            Connection c = db.take();
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE stock SET quantity = quantity - 1 WHERE item_id = ? AND quantity > 0")) {
                ps.setInt(1, item);
                // autocommit is on: this change is committed the moment the statement finishes
                boolean ok = ps.executeUpdate() == 1;
                Http.reply(ex, ok ? 200 : 409, ok ? "reserved" : "out of stock");
            } catch (Exception e) {
                Http.reply(ex, 500, e.toString());
            } finally {
                db.giveBack(c);
            }
        });
        System.out.println("inventory listening on 8082");
    }
}
