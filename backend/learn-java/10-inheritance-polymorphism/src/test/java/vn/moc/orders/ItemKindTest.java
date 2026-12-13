package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ItemKindTest {

    @Test
    void pastryKeepsPriceAndName() {
        MenuItem pastry = new Pastry(4, "Bánh mì que", 15_000);

        assertEquals(15_000, pastry.unitPrice());
        assertEquals("Bánh mì que", pastry.description());
    }

    @Test
    void largeCupDrinkAddsTenThousand() {
        MenuItem regularCup = new Drink(1, "Cà phê sữa", 35_000, false);
        MenuItem largeCup = new Drink(1, "Cà phê sữa", 35_000, true);

        assertEquals(35_000, regularCup.unitPrice());
        assertEquals(45_000, largeCup.unitPrice());
        assertEquals("Cà phê sữa (large cup)", largeCup.description());
    }

    @Test
    void icedDrinkAddsCupFeeAfterCupSize() {
        MenuItem isLargeCup = new IcedDrink(3, "Trà đào", 45_000, true);

        assertEquals(58_000, isLargeCup.unitPrice()); // 45,000 + 10,000 large cup + 3,000 plastic cup
        assertEquals("Trà đào (large cup), iced", isLargeCup.description());
    }

    @Test
    void orderLineCopiesPriceAndDescriptionByItemKind() {
        Order order = new Order("Mai");
        order.addItem(new IcedDrink(3, "Trà đào", 45_000, true), 2);
        order.addItem(new Pastry(4, "Bánh mì que", 15_000), 2);

        assertEquals(146_000, order.totalAmount()); // 2 x 58.000 + 2 x 15.000
        assertEquals("Trà đào (large cup), iced", order.getLines().get(0).getItemName());
    }
}
