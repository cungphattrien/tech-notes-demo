package vn.moc.orders.experiments;

import java.util.Optional;
import vn.moc.orders.Order;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;

// Using Optional with the order book, and three common traps.
public class TryOptional {

    static int newOrderCount = 0;

    static Order guestOrder() {
        newOrderCount++;
        return new Order("Walk-in customer");
    }

    public static void main(String[] args) {
        DailyOrderBook book = new DailyOrderBook();
        Order lan = new Order("Lan");
        lan.addItem(Menu.ofMocShop().pick("tra-dao"), 2);
        book.receive(lan);

        // 1. Get the value with a fallback, no if/null needed.
        System.out.println("Code 1 belongs to: " + book.find(1).map(Order::getCustomerName).orElse("(none)"));
        System.out.println("Code 7 belongs to: " + book.find(7).map(Order::getCustomerName).orElse("(none)"));

        // 2. If it is missing, throw a meaningful error instead of a NullPointerException on some other line.
        try {
            book.find(7).orElseThrow(() -> new IllegalArgumentException("No order with code 7"));
        } catch (IllegalArgumentException e) {
            System.out.println("orElseThrow: " + e.getMessage());
        }

        // Trap 1: get() on an empty Optional.
        try {
            book.find(7).get();
        } catch (RuntimeException e) {
            System.out.println("The get() trap: " + e);
        }

        // Trap 2: Optional.of(null).
        try {
            Optional.of(book.orderCount() > 5 ? lan : null);
        } catch (RuntimeException e) {
            System.out.println("The Optional.of(null) trap: " + e.getClass().getSimpleName());
        }

        // Trap 3: orElse always computes the fallback, even when the order exists; orElseGet only computes it when empty.
        book.find(1).orElse(guestOrder());
        System.out.println("orElse when order 1 exists: creates a new order " + newOrderCount + " times");
        newOrderCount = 0;
        book.find(1).orElseGet(TryOptional::guestOrder);
        System.out.println("orElseGet when order 1 exists: creates a new order " + newOrderCount + " times");
    }
}
