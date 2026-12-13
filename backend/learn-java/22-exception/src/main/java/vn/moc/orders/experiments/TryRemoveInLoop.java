package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// At the end of the day remove empty orders (the customer opened an order and ordered nothing) from the list.
// The most natural way is for-each with remove inside the loop. Try it with two different lists.
public class TryRemoveInLoop {

    static List<Order> createList(String... customer) {
        Menu menu = Menu.ofMocShop();
        List<Order> orders = new ArrayList<>();
        for (String name : customer) {
            Order order = new Order(name.replace("*", ""));
            if (!name.endsWith("*")) {                // a name with * is an empty order
                order.addItem(menu.pick("ca-phe-sua"), 1);
            }
            orders.add(order);
        }
        return orders;
    }

    static void removeEmptyOrdersWithForEach(List<Order> orders) {
        for (Order order : orders) {
            if (order.getLines().isEmpty()) {
                orders.remove(order);
            }
        }
    }

    static List<String> name(List<Order> orders) {
        List<String> list = new ArrayList<>();
        for (Order d : orders) {
            list.add(d.getCustomerName() + (d.getLines().isEmpty() ? " (empty)" : ""));
        }
        return list;
    }

    public static void main(String[] args) {
        List<Order> a = createList("Lan", "Mai*", "Hùng", "Bảo");
        try {
            removeEmptyOrdersWithForEach(a);
            System.out.println("A, for-each: " + name(a));
        } catch (ConcurrentModificationException e) {
            System.out.println("A, for-each: " + e);
        }

        List<Order> b = createList("Lan", "Mai", "Hùng*", "Bảo*");
        removeEmptyOrdersWithForEach(b);
        System.out.println("B, for-each: " + name(b));

        List<Order> c = createList("Lan", "Mai", "Hùng*", "Bảo*");
        c.removeIf(order -> order.getLines().isEmpty());
        System.out.println("B, removeIf: " + name(c));
    }
}
