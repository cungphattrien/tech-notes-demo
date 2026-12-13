package vn.moc.orders;

import org.apache.commons.lang3.StringUtils;

public class App {
    public static void main(String[] args) {
        String[] item = {"Cà phê sữa", "Bánh mì que"};
        int[] quantity = {2, 2};
        long[] unitPrice = {35_000, 15_000};

        System.out.println(StringUtils.center(" BILL - QUAN MOC ", 40, '='));
        for (int i = 0; i < item.length; i++) {
            long lineTotal = quantity[i] * unitPrice[i];
            System.out.println(StringUtils.rightPad(quantity[i] + " x " + item[i], 28)
                    + StringUtils.leftPad(String.valueOf(lineTotal), 12));
        }

        long total = OrderCalculator.calculateTotal(quantity, unitPrice);
        long discount = OrderCalculator.calculateDiscount(total);
        System.out.println(StringUtils.repeat('-', 40));
        System.out.println(StringUtils.rightPad("Total", 28) + StringUtils.leftPad(String.valueOf(total), 12));
        System.out.println(StringUtils.rightPad("10% off", 28) + StringUtils.leftPad("-" + discount, 12));
        System.out.println(StringUtils.rightPad("To pay", 28) + StringUtils.leftPad(String.valueOf(total - discount), 12));
    }
}
