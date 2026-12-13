package vn.moc.orders;

import org.apache.commons.lang3.StringUtils;

public class App {
    public static void main(String[] args) {
        MenuItem largeIcedPeachTeaWithTapioca = new Drink(3, "Trà đào", 45_000, Option.LARGE_CUP, Option.ICE, Option.TAPIOCA);
        MenuItem hotMilkCoffee = new Drink(1, "Cà phê sữa", 35_000, Option.HOT);
        Combo morningCombo = new Combo("MORNING", "Combo sáng", 45_000,
                new Pastry(4, "Bánh mì que", 15_000), new Drink(1, "Cà phê sữa", 35_000, Option.ICE));

        Order order = new Order("Mai");
        order.addItem(largeIcedPeachTeaWithTapioca, 2);
        order.addItem(hotMilkCoffee, 1);
        order.addItem(morningCombo, 1);
        order.addItem(new Voucher(100_000), 1);   // Mai buys one more gift voucher

        System.out.println(StringUtils.center(" BILL - QUAN MOC ", 64, '='));
        System.out.println("Customer: " + order.getCustomerName());
        for (OrderLine line : order.getLines()) {
            System.out.println(StringUtils.rightPad(line.getQuantity() + " x " + line.getItemName(), 54)
                    + StringUtils.leftPad(String.valueOf(line.lineTotal()), 10));
        }
        System.out.println(StringUtils.repeat('-', 64));
        System.out.println(StringUtils.rightPad("Total", 54) + StringUtils.leftPad(String.valueOf(order.totalAmount()), 10));
        System.out.println("  (discountable: " + order.discountableTotal() + ")");
        System.out.println(StringUtils.rightPad("10% off", 54) + StringUtils.leftPad("-" + order.discount(), 10));
        System.out.println(StringUtils.rightPad("To pay", 54) + StringUtils.leftPad(String.valueOf(order.payable()), 10));
    }
}
