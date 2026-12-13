package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderTest {

    MenuItem peachTea;
    MenuItem milkCoffee;

    @BeforeEach
    void createMenu() {
        peachTea = new Drink(3, "Trà đào", 45_000, false);
        milkCoffee = new Drink(1, "Cà phê sữa", 35_000, false);
    }

    @Test
    void maiOrderComputesTotalDiscountAndPayable() {
        Order order = new Order("Mai");
        order.addItem(peachTea, 3);
        order.addItem(milkCoffee, 1);

        assertEquals(170_000, order.totalAmount());
        assertEquals(17_000, order.discount());
        assertEquals(153_000, order.payable());
    }

    @Test
    void nonPositiveQuantityThrows() {
        Order order = new Order("Mai");

        assertThrows(IllegalArgumentException.class, () -> order.addItem(peachTea, 0));
        assertEquals(0, order.getLines().size());
    }

    @Test
    void lineListCannotBeModifiedFromOutside() {
        Order order = new Order("Mai");
        order.addItem(peachTea, 3);

        assertThrows(UnsupportedOperationException.class, () -> order.getLines().clear());
        assertEquals(135_000, order.totalAmount());
    }

    @Test
    void blankCustomerNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Order("  "));
    }
}
