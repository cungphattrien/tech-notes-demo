package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// The same job, "sort orders by payable amount, most expensive first", written three ways: anonymous class, lambda, method reference.
public class TryLambda {

    static List<Order> createOrders() {
        Menu menu = Menu.ofMocShop();
        Order lan = new Order("Lan");
        lan.addItem(menu.pick("tra-dao"), 2);              // 90.000
        Order mai = new Order("Mai");
        mai.addItem(menu.pick("ca-phe-sua"), 1);           // 35.000
        Order hung = new Order("Hùng");
        hung.addItem(menu.pick("tra-dao"), 3);             // 135,000, 10% off from 100,000: payable 121,500
        return new ArrayList<>(List.of(lan, mai, hung));
    }

    static List<String> name(List<Order> orders) {
        List<String> list = new ArrayList<>();
        for (Order d : orders) {
            list.add(d.getCustomerName() + " " + d.payable());
        }
        return list;
    }

    public static void main(String[] args) {
        // 1. Anonymous class: the way to write it before Java 8.
        List<Order> a = createOrders();
        a.sort(new Comparator<Order>() {
            @Override
            public int compare(Order x, Order y) {
                return Long.compare(y.payable(), x.payable());
            }
        });
        System.out.println("Anonymous class:  " + name(a));

        // 2. Lambda: only the parameters and the body remain. Comparator has exactly one abstract method (a functional interface).
        List<Order> b = createOrders();
        b.sort((x, y) -> Long.compare(y.payable(), x.payable()));
        System.out.println("Lambda:           " + name(b));

        // 3. Method reference: Order::payable means "for each order, call payable()".
        List<Order> c = createOrders();
        c.sort(Comparator.comparingLong(Order::payable).reversed());
        System.out.println("Method reference: " + name(c));

        // A lambda is also a value: assign it to a variable, pass it around, combine it.
        Predicate<Order> bigOrder = order -> order.payable() >= 100_000;
        Predicate<Order> ofLan = order -> order.getCustomerName().equals("Lan");
        for (Order d : createOrders()) {
            System.out.printf("%-4s big order: %-5b Lan's or a big order: %b%n",
                    d.getCustomerName(), bigOrder.test(d), ofLan.or(bigOrder).test(d));
        }
    }
}
