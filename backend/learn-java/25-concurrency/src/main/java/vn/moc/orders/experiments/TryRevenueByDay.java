package vn.moc.orders.experiments;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import vn.moc.orders.Order;
import vn.moc.orders.OrderStatus;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;

// Three orders around midnight. The revenue "per day" comes out differently depending on which time zone the day is worked out in.
public class TryRevenueByDay {

    public static void main(String[] args) {
        Menu menu = Menu.ofMocShop();
        DailyOrderBook book = new DailyOrderBook();
        book.receive(order(menu, "Lan", "2026-12-13T16:30:00Z"));   // 23:30 on the 13th in Vietnam
        book.receive(order(menu, "Hùng", "2026-12-13T17:30:00Z"));  // 00:30 on the 14th in Vietnam
        book.receive(order(menu, "Mai", "2026-12-14T03:00:00Z"));   // 10:00 on the 14th in Vietnam

        System.out.println("by UTC day:         " + book.revenueByDay(ZoneOffset.UTC));
        System.out.println("by Vietnam day:     " + book.revenueByDay(ZoneId.of("Asia/Ho_Chi_Minh")));
    }

    // Each order is 1 milk coffee (35,000), paid, placed at clockAt (UTC time, the Z at the end).
    static Order order(Menu menu, String customer, String clockAt) {
        Order d = new Order(customer);
        d.addItem(menu.pick("ca-phe-sua"), 1);
        d.recordPlacedAt(Instant.parse(clockAt));
        d.moveTo(OrderStatus.PAID);
        return d;
    }
}
