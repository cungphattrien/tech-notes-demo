package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Placed time, happy hour and revenue per day on a server running UTC, with the shop in Vietnam (UTC+7).
class TimeTest {

    Menu menu = Menu.ofMocShop();

    @TempDir
    Path dir;

    static Clock clockAt(String instant) {
        return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
    }

    Order paidOrders(String customer, String placedAt) {
        Order d = new Order(customer);
        d.addItem(menu.pick("ca-phe-sua"), 1);   // 35.000
        d.recordPlacedAt(Instant.parse(placedAt));
        d.moveTo(OrderStatus.PAID);
        return d;
    }

    @Test
    void orderBookRecordsPlacedAtFromClock() {
        DailyOrderBook book = new DailyOrderBook(clockAt("2026-12-14T07:05:00Z"));
        Order order = new Order("Lan");

        book.receive(order);

        assertEquals(Instant.parse("2026-12-14T07:05:00Z"), order.getPlacedAt());
    }

    @Test
    void happyHourUsesShopTimeEvenOnUtcServer() {
        Clock server = clockAt("2026-12-14T07:05:00Z");                 // 14:05 in Vietnam
        Order order = new Order("Hùng");
        order.addItem(menu.pick("tra-dao"), 2);                       // 90.000

        HappyHourDiscount byShop = new HappyHourDiscount(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, server, HappyHourDiscount.SHOP_HOURS);
        HappyHourDiscount byMachine = new HappyHourDiscount(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, server);

        assertEquals(18_000, byShop.discount(order));
        assertEquals(0, byMachine.discount(order));                            // the bug of the old constructor on a UTC server
    }

    @Test
    void revenueByVietnamDayNotUtcDay() {
        DailyOrderBook book = new DailyOrderBook();
        book.receive(paidOrders("Lan", "2026-12-13T16:30:00Z"));            // 23:30 on the 13th in Vietnam
        book.receive(paidOrders("Hùng", "2026-12-13T17:30:00Z"));           // 00:30 on the 14th in Vietnam

        Map<LocalDate, Long> byDay = book.revenueByDay(HappyHourDiscount.SHOP_HOURS);

        assertEquals(Map.of(LocalDate.of(2026, 12, 13), 35_000L, LocalDate.of(2026, 12, 14), 35_000L), byDay);
    }

    @Test
    void orderWaitingOverFifteenMinutes() {
        DailyOrderBook book = new DailyOrderBook(clockAt("2026-12-14T07:20:00Z"));
        Order lan = new Order("Lan");
        lan.recordPlacedAt(Instant.parse("2026-12-14T07:01:00Z"));
        Order hung = new Order("Hùng");
        hung.recordPlacedAt(Instant.parse("2026-12-14T07:12:00Z"));
        book.receive(lan);
        book.receive(hung);

        assertEquals(List.of(lan), book.overdueOrder(Duration.ofMinutes(15)));
    }

    @Test
    void saveAndReadBackKeepsPlacedAt() throws IOException {
        Order lan = paidOrders("Lan", "2026-12-14T07:05:00Z");
        Path file = dir.resolve("order-book.json");
        OrderStore save = new OrderStore();

        save.write(List.of(lan), file);

        assertEquals(true, Files.readString(file).contains("\"placedAt\" : \"2026-12-14T07:05:00Z\""));
        assertEquals(Instant.parse("2026-12-14T07:05:00Z"), save.doc(file).get(0).getPlacedAt());
    }

    @Test
    void oldFileWithoutPlacedAtGivesNullPlacedAt() throws IOException {
        Files.writeString(dir.resolve("old.json"), "[{\"customer\":\"Lan\",\"status\":\"NEW\",\"lines\":[]}]");

        assertNull(new OrderStore().doc(dir.resolve("old.json")).get(0).getPlacedAt());
    }
}
