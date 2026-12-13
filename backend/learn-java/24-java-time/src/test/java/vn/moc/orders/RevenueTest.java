package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.LongSummaryStatistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// An end-of-day report written with Stream: only paid orders (PAID, DONE) are counted.
class RevenueTest {

    Menu menu;
    DailyOrderBook book;

    @BeforeEach
    void prepare() {
        menu = Menu.ofMocShop();
        book = new DailyOrderBook();
    }

    Order order(String customer, String code, int quantity, OrderStatus... status) {
        Order d = new Order(customer);
        d.addItem(menu.pick(code), quantity);
        book.receive(d);
        for (OrderStatus t : status) {
            d.moveTo(t);
        }
        return d;
    }

    @Test
    void revenueOnlyCountsPaidOrders() {
        order("Lan", "tra-dao", 2, OrderStatus.PAID, OrderStatus.DONE);   // 90.000
        order("Mai", "ca-phe-sua", 1, OrderStatus.CANCELLED);              // cancelled: not counted
        order("Bảo", "bac-xiu", 1);                                        // not paid: not counted
        order("Hùng", "banh-mi-que", 2, OrderStatus.PAID);                 // 30.000

        assertEquals(120_000, book.revenue());
    }

    @Test
    void statsInOnePass() {
        order("Lan", "tra-dao", 2, OrderStatus.PAID);          // 90.000
        order("Hùng", "banh-mi-que", 2, OrderStatus.PAID);     // 30.000

        LongSummaryStatistics stats = book.paidOrderStats();
        assertEquals(2, stats.getCount());
        assertEquals(30_000, stats.getMin());
        assertEquals(90_000, stats.getMax());
        assertEquals(60_000.0, stats.getAverage());
    }

    @Test
    void topSpenderMergesOrdersOfSameCustomer() {
        order("Lan", "banh-mi-que", 4, OrderStatus.PAID);      // 60.000
        order("lan ", "ca-phe-sua", 1, OrderStatus.PAID);      // 35,000: the same customer Lan, total 95,000
        order("Hùng", "tra-dao", 2, OrderStatus.PAID);         // 90.000

        assertEquals(new CustomerSpend("lan", 95_000), book.topSpender().orElseThrow());
    }

    @Test
    void noPaidOrderMeansNoTopSpender() {
        order("Lan", "tra-dao", 1);

        assertTrue(book.topSpender().isEmpty());
        assertEquals(0, book.revenue());
    }

    @Test
    void customersOfDayNeverBreaksWhenOneCustomerHasManyOrders() {
        order("Mai", "tra-dao", 1);
        order("Lan", "tra-dao", 1);
        order("mai ", "ca-phe-sua", 1);                         // toMap without a merge function would throw an error here

        assertEquals(List.of("Mai", "Lan"), List.copyOf(book.customersOfDay()));
    }
}
