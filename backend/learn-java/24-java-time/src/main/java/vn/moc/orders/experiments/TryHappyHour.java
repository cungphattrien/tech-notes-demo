package vn.moc.orders.experiments;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import vn.moc.orders.HappyHourDiscount;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// Happy hour 14:00-16:00 on a server running UTC. At that moment it is 14:05 in the shop.
public class TryHappyHour {

    public static void main(String[] args) {
        Clock utcServer = Clock.fixed(Instant.parse("2026-12-14T07:05:00Z"), ZoneOffset.UTC);
        Order order = new Order("Hùng");
        order.addItem(Menu.ofMocShop().pick("tra-dao"), 2);          // 90.000

        HappyHourDiscount oldFile = new HappyHourDiscount(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, utcServer);
        HappyHourDiscount newStatus = new HappyHourDiscount(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, utcServer, HappyHourDiscount.SHOP_HOURS);

        System.out.println("server time sees:        " + LocalTime.now(utcServer));
        System.out.println("discount by machine zone:" + oldFile.discount(order));
        System.out.println("discount by shop time:   " + newStatus.discount(order));
    }
}
