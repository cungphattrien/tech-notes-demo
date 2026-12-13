package vn.moc.orders;

import org.apache.commons.lang3.StringUtils;

public class App {
    public static void main(String[] args) {
        MenuItem largePeachTea = new IcedDrink(3, "Trà đào", 45_000, true);
        MenuItem milkCoffee = new Drink(1, "Cà phê sữa", 35_000, false);
        MenuItem banhMiQue = new Pastry(4, "Bánh mì que", 15_000);

        Order order = new Order("Mai");
        order.addItem(largePeachTea, 2);
        order.addItem(milkCoffee, 1);
        order.addItem(banhMiQue, 2);
        order.addItem(new Voucher(100_000), 1);   // Mai buys one more gift voucher

        System.out.println(StringUtils.center(" BILL - QUAN MOC ", 40, '='));
        System.out.println("Customer: " + order.getCustomerName());
        for (OrderLine line : order.getLines()) {
            System.out.println(StringUtils.rightPad(line.getQuantity() + " x " + line.getItemName(), 28)
                    + StringUtils.leftPad(String.valueOf(line.lineTotal()), 12));
        }
        System.out.println(StringUtils.repeat('-', 40));
        System.out.println(StringUtils.rightPad("Total", 28) + StringUtils.leftPad(String.valueOf(order.totalAmount()), 12));
        System.out.println(StringUtils.rightPad("  (discountable: " + order.discountableTotal() + ")", 40));
        System.out.println(StringUtils.rightPad("10% off", 28) + StringUtils.leftPad("-" + order.discount(), 12));
        System.out.println(StringUtils.rightPad("To pay", 28) + StringUtils.leftPad(String.valueOf(order.payable()), 12));
    }
}
