package vn.moc.orders.experiments;

import vn.moc.orders.Drink;
import vn.moc.orders.MenuItem;
import vn.moc.orders.Order;

// Compare the getter that exposes the inner list (OrderLeakingGetter) with the getter that returns a read-only copy (Order).
public class TryEncapsulation {

    public static void main(String[] args) {
        MenuItem peachTea = new Drink(3, "Trà đào", 45_000, false);

        OrderLeakingGetter leakingGetter = new OrderLeakingGetter();
        leakingGetter.addItem(peachTea, 3);
        leakingGetter.getLines().clear();               // someone only meant to "look" at the item lines...
        System.out.println("OrderLeakingGetter after clear(): total " + leakingGetter.totalAmount());

        Order order = new Order("Mai");
        order.addItem(peachTea, 3);
        try {
            order.getLines().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("Order: clear() is blocked with " + e.getClass().getSimpleName());
        }
        System.out.println("Order still has: total " + order.totalAmount());

        try {
            order.addItem(peachTea, -1);
        } catch (IllegalArgumentException e) {
            System.out.println("addItem(-1): " + e.getMessage());
        }
    }
}
