package vn.moc.orders.experiments;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import vn.moc.orders.Order;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;

// Duration (a span of time in seconds) and Period (in days, months, years on the calendar).
public class TryDuration {

    public static void main(String[] args) {
        Menu menu = Menu.ofMocShop();
        Clock now = Clock.fixed(Instant.parse("2026-12-14T07:20:00Z"), ZoneOffset.UTC);   // 14:20 at the shop
        DailyOrderBook book = new DailyOrderBook(now);
        book.receive(order(menu, "Lan", "2026-12-14T07:01:00Z"));    // waited 19 minutes
        book.receive(order(menu, "Hùng", "2026-12-14T07:12:00Z"));   // waited 8 minutes
        for (Order d : book.overdueOrder(Duration.ofMinutes(15))) {
            System.out.println("waited over 15 minutes: " + d.getCustomerName() + ", has waited "
                    + Duration.between(d.getPlacedAt(), now.instant()).toMinutes() + " minutes");
        }

        // The day Paris switches to summer time: 02:00 jumps straight to 03:00, so that day has only 23 hours.
        ZonedDateTime beforeDst = ZonedDateTime.of(2026, 3, 28, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
        System.out.println("add Period of 1 day:      " + beforeDst.plus(Period.ofDays(1)));
        System.out.println("add Duration of 24 hours:  " + beforeDst.plus(Duration.ofHours(24)));
    }

    static Order order(Menu menu, String customer, String clockAt) {
        Order d = new Order(customer);
        d.addItem(menu.pick("bac-xiu"), 1);
        d.recordPlacedAt(Instant.parse(clockAt));
        return d;
    }
}
