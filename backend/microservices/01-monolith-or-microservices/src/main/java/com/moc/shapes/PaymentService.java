package com.moc.shapes;

import java.sql.Connection;
import java.sql.PreparedStatement;

/** Shape B, service 3 of 3: owns the payments table. POST /charge?order=7&amount=35000 */
public final class PaymentService {
    public static void main(String[] args) throws Exception {
        Db db = Db.connectWithRetry("payment_db", 4);
        db.execute("CREATE TABLE IF NOT EXISTS payments (order_id int, amount bigint)");

        var server = Http.start(8083);
        server.createContext("/charge", ex -> {
            var q = Http.query(ex);
            long amount = Long.parseLong(q.get("amount"));
            if (amount == Http.DECLINED_AMOUNT) {
                Http.reply(ex, 402, "payment declined");
                return;
            }
            Connection c = db.take();
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO payments VALUES (?, ?)")) {
                ps.setInt(1, Integer.parseInt(q.get("order")));
                ps.setLong(2, amount);
                ps.executeUpdate();
                Http.reply(ex, 200, "charged");
            } catch (Exception e) {
                Http.reply(ex, 500, e.toString());
            } finally {
                db.giveBack(c);
            }
        });
        System.out.println("payment listening on 8083");
    }
}
