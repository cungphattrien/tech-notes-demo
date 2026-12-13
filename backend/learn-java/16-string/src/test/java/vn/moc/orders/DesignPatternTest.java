package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DesignPatternTest {

    Menu menu = Menu.ofMocShop();

    // ---------- Builder ----------

    @Test
    void builderCreatesFullDeliveryOrder() {
        Order order = Order.forCustomer("Hùng")
                .deliveryAddress("12 Lý Thường Kiệt, Quận 10")
                .phone("0901234567")
                .note("Less ice")
                .build();

        assertTrue(order.isDelivery());
        assertEquals("0901234567", order.getPhone());
        assertEquals("Less ice", order.getNote());
    }

    @Test
    void builderWithoutAddressIsDineInOrder() {
        Order order = Order.forCustomer("Mai").build();

        assertFalse(order.isDelivery());
        order.addItem(menu.pick("tra-dao"), 3);
        assertEquals(13_500, order.discount());   // the default is still 10% off from 100,000
    }

    @Test
    void builderRejectsInvalidPhone() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> Order.forCustomer("Hùng").phone("12 Lý Thường Kiệt, Quận 10"));

        assertEquals("Invalid phone number: 12 Lý Thường Kiệt, Quận 10", error.getMessage());
    }

    @Test
    void builderRejectsAddressWithoutPhone() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> Order.forCustomer("Hùng").deliveryAddress("12 Lý Thường Kiệt, Quận 10").build());

        assertEquals("A delivery order needs both an address and a phone number", error.getMessage());
    }

    // ---------- Factory ----------

    @Test
    void menuCreatesCorrectKindAndPrice() {
        MenuItem peachTea = menu.pick("tra-dao", Option.ICE);
        MenuItem pastry = menu.pick("banh-mi-que");

        assertInstanceOf(Drink.class, peachTea);
        assertInstanceOf(Pastry.class, pastry);
        assertEquals(48_000, peachTea.unitPrice());
        assertEquals(new Drink(3, "Trà đào", 45_000, Option.ICE), peachTea);
    }

    @Test
    void menuThrowsOnUnknownCode() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> menu.pick("tra-sua"));

        assertTrue(error.getMessage().startsWith("No item with code tra-sua"));
    }

    @Test
    void pastryDoesNotAcceptOptions() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> menu.pick("banh-mi-que", Option.ICE));

        assertEquals("Bánh mì que has no options", error.getMessage());
    }

    // ---------- Strategy ----------

    @Test
    void receiptFollowsChosenOrder() {
        Order order = Order.forCustomer("Mai").rule(DiscountRule.NO_DISCOUNT).build();
        order.addItem(menu.pick("banh-mi-que"), 1);   // 15.000
        order.addItem(menu.pick("tra-dao"), 2);       // 90.000

        String byOrdered = new ReceiptPrinter().in(order);
        String priciestFirst = new ReceiptPrinter(ReceiptPrinter.PRICIEST_FIRST).in(order);

        assertTrue(byOrdered.indexOf("Bánh mì que") < byOrdered.indexOf("Trà đào"));
        assertTrue(priciestFirst.indexOf("Trà đào") < priciestFirst.indexOf("Bánh mì que"));
    }

    @Test
    void lambdaIsAlsoARule() {
        DiscountRule birthday = order -> Math.min(20_000, order.discountableTotal());
        Order order = Order.forCustomer("Mai").rule(birthday).build();
        order.addItem(menu.pick("banh-mi-que"), 1);

        assertEquals(15_000, order.discount());
        assertEquals(0, order.payable());
    }
}
