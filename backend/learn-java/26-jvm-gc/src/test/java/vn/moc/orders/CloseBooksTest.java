package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

// End-of-day closing: take out all orders, the book is empty again, and the new day's order codes do not collide with the old ones.
class CloseBooksTest {

    @Test
    void closeDayReturnsEveryOrderAndClearsBook() {
        DailyOrderBook book = new DailyOrderBook();
        Order lan = new Order("Lan");
        Order hung = new Order("Hùng");
        book.receive(lan);
        book.receive(hung);

        List<Order> allDay = book.closeDay();

        assertEquals(List.of(lan, hung), allDay);
        assertEquals(0, book.orderCount());
        assertEquals(0, book.ordersWaitingForPrep());
        assertTrue(book.nextToPrepare().isEmpty());
    }

    @Test
    void nextDayOrderCodeKeepsIncreasing() {
        DailyOrderBook book = new DailyOrderBook();
        book.receive(new Order("Lan"));
        book.receive(new Order("Hùng"));
        book.closeDay();

        long newCode = book.receive(new Order("Mai"));

        assertEquals(3, newCode);
    }
}
