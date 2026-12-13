package vn.moc.orders.experiments;

import vn.moc.orders.Order;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;

// The shop is open "forever" and the order book never deletes old orders. Run with -Xmx64m to see the outcome quickly.
public class TryOutOfMemory {

    public static void main(String[] args) {
        Menu menu = Menu.ofMocShop();
        DailyOrderBook book = new DailyOrderBook();
        Runtime runtime = Runtime.getRuntime();
        for (long i = 1; ; i++) {
            Order order = new Order("Customer " + i);
            order.addItem(menu.pick("ca-phe-sua"), 1);
            book.receive(order);
            if (i % 50_000 == 0) {
                System.out.printf("%,d orders in the book, heap in use %d MB%n", i, (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024);
            }
        }
    }
}
