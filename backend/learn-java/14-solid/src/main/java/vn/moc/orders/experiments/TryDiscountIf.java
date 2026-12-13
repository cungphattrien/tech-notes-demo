package vn.moc.orders.experiments;

import java.time.LocalTime;
import vn.moc.orders.Drink;
import vn.moc.orders.Order;
import vn.moc.orders.Option;

// Lan is a regular customer, orders 3 iced peach teas at 15:00 (happy hour). The shop wants the customer to get the most favourable rate.
public class TryDiscountIf {

    public static void main(String[] args) {
        Order order = new Order("Lan");
        order.addItem(new Drink(3, "Trà đào", 45_000, Option.ICE), 3);   // 3 x 48.000 = 144.000

        long discount = IfDiscountCalculator.discount(order, true, LocalTime.of(15, 0));
        System.out.println("Total " + order.totalAmount() + ", discount " + discount + " (expected 20% = " + order.totalAmount() * 20 / 100 + ")");
    }
}
