package vn.moc.orders.experiments;

import java.time.LocalTime;
import vn.moc.orders.Order;

// The first approach: every discount rule goes into one method; a new rule means a new parameter and a new if.
public class IfDiscountCalculator {

    public static long discount(Order order, boolean regulars, LocalTime hour) {
        long total = order.discountableTotal();
        if (regulars) {
            return total * 5 / 100;                       // regular customer: 5%
        }
        if (!hour.isBefore(LocalTime.of(14, 0)) && hour.isBefore(LocalTime.of(16, 0))) {
            return total * 20 / 100;                      // happy hour 14:00-16:00: 20%
        }
        if (total >= 100_000) {
            return total * 10 / 100;                      // order from 100,000: 10%
        }
        return 0;
    }
}
