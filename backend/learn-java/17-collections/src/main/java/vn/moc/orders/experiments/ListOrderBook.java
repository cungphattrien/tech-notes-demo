package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.List;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// The first version of the order book: every order in an ArrayList, and the order code is the position in the list plus 1.
// Works correctly until the first time an order is cancelled.
public class ListOrderBook {

    private final List<Order> orders = new ArrayList<>();

    long receive(Order order) {
        orders.add(order);
        return orders.size();             // order 1 has code 1, order 2 has code 2...
    }

    Order find(long code) {
        return orders.get((int) code - 1);
    }

    void cancel(long code) {
        orders.remove((int) code - 1);
    }

    public static void main(String[] args) {
        Menu menu = Menu.ofMocShop();
        ListOrderBook book = new ListOrderBook();
        for (String customer : new String[] {"Lan", "Mai", "Hùng", "Bảo"}) {
            Order order = new Order(customer);
            order.addItem(menu.pick("tra-dao"), 1);
            System.out.println("Received order code " + book.receive(order) + " of " + customer);
        }

        System.out.println("Find code 3: " + book.find(3).getCustomerName());
        book.cancel(2);
        System.out.println("Cancelled code 2 (Mai)");
        System.out.println("Find code 3: " + book.find(3).getCustomerName());
        System.out.println("Find code 4: " + book.find(4).getCustomerName());
    }
}
