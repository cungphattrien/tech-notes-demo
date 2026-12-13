package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ItemKindTest {

    @Test
    void pastryKeepsPriceAndName() {
        MenuItem pastry = new Pastry(4, "Bánh mì que", 15_000);

        assertEquals(15_000, pastry.unitPrice());
        assertEquals("Bánh mì que", pastry.description());
    }

    @Test
    void drinkWithoutOptionsKeepsBasePrice() {
        MenuItem coffee = new Drink(1, "Cà phê sữa", 35_000);

        assertEquals(35_000, coffee.unitPrice());
        assertEquals("Cà phê sữa", coffee.description());
    }

    @Test
    void optionsAddUpSurcharges() {
        MenuItem peachTea = new Drink(3, "Trà đào", 45_000, Option.LARGE_CUP, Option.ICE, Option.TAPIOCA);

        assertEquals(66_000, peachTea.unitPrice()); // 45.000 + 10.000 + 3.000 + 8.000
        assertEquals("Trà đào (ly lớn, đá, trân châu)", peachTea.description());
    }

    @Test
    void sameToppingSamePriceHotOrIced() {
        long iced = new Drink(3, "Trà đào", 45_000, Option.ICE, Option.TAPIOCA).unitPrice();
        long regular = new Drink(3, "Trà đào", 45_000, Option.TAPIOCA).unitPrice();

        assertEquals(Option.ICE.surcharge(), iced - regular);   // differs by exactly the plastic cup fee
    }

    @Test
    void cannotBeHotAndIced() {
        assertThrows(IllegalArgumentException.class,
                () -> new Drink(1, "Cà phê sữa", 35_000, Option.HOT, Option.ICE));
    }

    @Test
    void voucherIsNotDiscountable() {
        Order order = new Order("Hùng");
        order.addItem(new Voucher(100_000), 1);
        order.addItem(new Drink(1, "Cà phê sữa", 35_000), 1);

        assertEquals(135_000, order.totalAmount());
        assertEquals(0, order.discount());
    }

    @Test
    void comboPriceFromPartsAndNoExtraDiscount() {
        Combo combo = new Combo("MORNING", "Combo sáng", 45_000,
                new Pastry(4, "Bánh mì que", 15_000), new Drink(1, "Cà phê sữa", 35_000, Option.ICE));

        assertEquals(53_000, combo.retailPrice());     // 15.000 + 38.000
        assertEquals(45_000, combo.unitPrice());
        assertFalse(combo.discountable());
        assertEquals("Combo sáng: Bánh mì que + Cà phê sữa (đá)", combo.description());
    }

    @Test
    void comboMoreExpensiveThanSeparateIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Combo("BAD", "Bad combo", 60_000,
                new Pastry(4, "Bánh mì que", 15_000), new Drink(1, "Cà phê sữa", 35_000)));
    }

    @Test
    void defaultItemIsDiscountable() {
        Sellable pastry = new Pastry(4, "Bánh mì que", 15_000);

        assertTrue(pastry.discountable());
        assertEquals("MON-4", pastry.code());
    }
}
