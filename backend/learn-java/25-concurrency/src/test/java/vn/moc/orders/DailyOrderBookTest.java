package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DailyOrderBookTest {

    Menu menu;
    DailyOrderBook book;

    @BeforeEach
    void prepare() {
        menu = Menu.ofMocShop();
        book = new DailyOrderBook();
    }

    Order order(String customer, String code, int quantity) {
        Order d = new Order(customer);
        d.addItem(menu.pick(code), quantity);
        return d;
    }

    @Test
    void cancellingOneOrderDoesNotShiftOtherCodes() {
        book.receive(order("Lan", "tra-dao", 1));
        book.receive(order("Mai", "tra-dao", 1));
        Order hung = order("Hùng", "tra-dao", 1);
        book.receive(hung);

        assertEquals(true, book.cancel(2));
        assertSame(hung, book.find(3).orElseThrow());   // the old List version returned the wrong order here
        assertTrue(book.find(2).isEmpty());
        assertFalse(book.cancel(2));               // cancel a second time: there is nothing left to cancel
    }

    @Test
    void codeIsNotReusedAfterCancel() {
        book.receive(order("Lan", "tra-dao", 1));
        book.cancel(1);

        assertEquals(2, book.receive(order("Mai", "tra-dao", 1)));
    }

    @Test
    void prepareInReceiptOrderAndSkipCancelled() {
        book.receive(order("Lan", "tra-dao", 1));
        book.receive(order("Mai", "tra-dao", 1));
        book.receive(order("Hùng", "tra-dao", 1));
        book.cancel(2);

        assertEquals(Optional.of(1L), book.nextToPrepare());
        assertEquals(Optional.of(3L), book.nextToPrepare());
        assertEquals(Optional.empty(), book.nextToPrepare());
    }

    @Test
    void customersOfDayOncePerPersonInOrderOfArrival() {
        book.receive(order("Mai", "tra-dao", 1));
        book.receive(order("Lan", "tra-dao", 1));
        book.receive(order("mai ", "ca-phe-sua", 1));
        book.receive(order("Hùng", "tra-dao", 1));

        assertEquals(List.of("Mai", "Lan", "Hùng"), List.copyOf(book.customersOfDay()));
        assertEquals(2, book.orderOf("MAI").size());
    }

    @Test
    void removeEmptyOrdersEvenWhenTwoEmptyAtEnd() {
        book.receive(order("Lan", "tra-dao", 1));
        book.receive(order("Mai", "tra-dao", 1));
        book.receive(new Order("Hùng"));           // two empty orders at the end: the case where for-each skips the last order
        book.receive(new Order("Bảo"));

        assertEquals(2, book.removeEmptyOrders());
        assertEquals(2, book.orderCount());
        assertEquals(2, book.ordersWaitingForPrep());
    }

    @Test
    void countQuantityAndBestSeller() {
        book.receive(order("Lan", "tra-dao", 2));
        book.receive(order("Mai", "ca-phe-sua", 1));
        book.receive(order("Hùng", "tra-dao", 1));
        book.receive(order("Bảo", "banh-mi-que", 2));

        assertEquals(Map.of("Trà đào", 3, "Cà phê sữa", 1, "Bánh mì que", 2), book.quantityByItem());
        List<BestSeller> top = book.bestSeller(2);
        assertEquals(new BestSeller("Trà đào", 3), top.get(0));
        assertEquals(new BestSeller("Bánh mì que", 2), top.get(1));
        assertEquals(3, book.bestSeller(10).size());
    }

    @Test
    void comboIgnoresItemOrder() {
        Order lan = order("Lan", "tra-dao", 1);
        lan.addItem(menu.pick("banh-mi-que"), 1);
        Order hung = order("Hùng", "banh-mi-que", 2);   // order the pastry first, peach tea second
        hung.addItem(menu.pick("tra-dao"), 1);
        book.receive(lan);
        book.receive(hung);
        book.receive(order("Mai", "tra-dao", 1));
        book.receive(new Order("Bảo"));                     // an empty order is not any combo

        Map<Set<String>, Integer> combo = book.countByCombo();

        assertEquals(2, combo.size());
        assertEquals(2, combo.get(Set.of("Trà đào", "Bánh mì que")));
        assertEquals(1, combo.get(Set.of("Trà đào")));
    }

    @Test
    void comboKeyCannotBeModified() {
        book.receive(order("Lan", "tra-dao", 1));
        Set<String> key = book.countByCombo().keySet().iterator().next();

        // An immutable key: nobody can change it after it is in the map, so it never gets "lost".
        assertThrows(UnsupportedOperationException.class, () -> key.add("Cà phê sữa"));
    }
}
