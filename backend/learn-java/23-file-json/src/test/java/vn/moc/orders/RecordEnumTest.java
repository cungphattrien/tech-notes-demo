package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RecordEnumTest {

    @ParameterizedTest
    @CsvSource({
        "NEW, PAID, true", "NEW, CANCELLED, true", "NEW, DONE, false",
        "PAID, DONE, true", "PAID, CANCELLED, true", "PAID, NEW, false",
        "DONE, CANCELLED, false", "CANCELLED, NEW, false"})
    void statusTransitionRule(OrderStatus from, OrderStatus copyTarget, boolean allowed) {
        assertEquals(allowed, from.canMoveTo(copyTarget));
    }

    @Test
    void doneOrderCannotBeCancelledAndKeepsStatus() {
        Order order = new Order("Lan");
        order.moveTo(OrderStatus.PAID);
        order.moveTo(OrderStatus.DONE);

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> order.moveTo(OrderStatus.CANCELLED));
        assertEquals("Cannot move the order from DONE to CANCELLED", error.getMessage());
        assertEquals(OrderStatus.DONE, order.getStatus());
    }

    @Test
    void countByStatusHasAllFourStatuses() {
        DailyOrderBook book = new DailyOrderBook();
        Order lan = new Order("Lan");
        book.receive(lan);
        book.receive(new Order("Mai"));
        lan.moveTo(OrderStatus.PAID);

        Map<OrderStatus, Long> count = book.countByStatus();
        assertEquals(List.of(OrderStatus.NEW, OrderStatus.PAID, OrderStatus.DONE, OrderStatus.CANCELLED), List.copyOf(count.keySet()));
        assertEquals(List.of(1L, 1L, 0L, 0L), List.copyOf(count.values()));
    }

    @Test
    void recordComparesByValueAndValidatesOnCreate() {
        assertEquals(new BestSeller("Trà đào", 3), new BestSeller("Trà đào", 3));
        assertThrows(IllegalArgumentException.class, () -> new BestSeller(" ", 3));
        assertThrows(IllegalArgumentException.class, () -> new BestSeller("Trà đào", 0));
    }

    @Test
    void comboCopiesSetOnCreateSoEditingOriginalHasNoEffect() {
        Set<String> item = new HashSet<>(Set.of("Trà đào", "Bánh mì que"));
        BestSellerCombo combo = new BestSellerCombo(item, 2);
        Set<BestSellerCombo> counted = new HashSet<>(Set.of(combo));

        item.add("Cà phê sữa");

        assertEquals(Set.of("Trà đào", "Bánh mì que"), combo.item());
        assertTrue(counted.contains(combo));
        assertThrows(UnsupportedOperationException.class, () -> combo.item().add("Bạc xỉu"));
        assertFalse(combo.item().contains("Cà phê sữa"));
    }

    @Test
    void popularComboReturnsRecord() {
        Menu menu = Menu.ofMocShop();
        DailyOrderBook book = new DailyOrderBook();
        for (String customer : new String[] {"Lan", "Hùng"}) {
            Order d = new Order(customer);
            d.addItem(menu.pick("tra-dao"), 1);
            d.addItem(menu.pick("banh-mi-que"), 1);
            book.receive(d);
        }

        assertEquals(List.of(new BestSellerCombo(Set.of("Trà đào", "Bánh mì que"), 2)), book.popularCombo(1));
    }
}
