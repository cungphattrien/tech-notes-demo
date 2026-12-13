package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.List;
import vn.moc.orders.Order;

// Old-style code (before Java 5, or written in a hurry): a List without a type parameter is called a raw type.
// The compiler only warns, it does not fail, and the real error only shows up when reading the list.
public class TryRawType {

    static List ordersOfDay() {
        List list = new ArrayList();
        list.add(new Order("Lan"));
        list.add("Mai");                  // passed a customer name instead of an order: no compile error at all
        list.add(new Order("Hùng"));
        return list;
    }

    public static void main(String[] args) {
        List<Order> orders = ordersOfDay();          // only an "unchecked conversion" warning
        System.out.println("The book has " + orders.size() + " orders");
        for (Order order : orders) {                    // ClassCastException on the second element
            System.out.println("Order of " + order.getCustomerName());
        }
    }
}
