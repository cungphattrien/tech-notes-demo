package vn.moc.orders.experiments;

import java.util.List;
import vn.moc.orders.Order;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;

// The same loop, but every 50,000 orders (one "day") it closes the book: takes the orders out (in real life: saves a file, makes a report),
// and then the book no longer holds them. Run 1,000,000 orders with -Xmx64m.
public class TryCloseBooks {

    public static void main(String[] args) {
        Menu menu = Menu.ofMocShop();
        DailyOrderBook book = new DailyOrderBook();
        Runtime runtime = Runtime.getRuntime();
        long revenue = 0;
        for (long i = 1; i <= 1_000_000; i++) {
            Order order = new Order("Customer " + i);
            order.addItem(menu.pick("ca-phe-sua"), 1);
            book.receive(order);
            if (i % 50_000 == 0) {
                List<Order> allDay = book.closeDay();
                revenue += allDay.stream().mapToLong(Order::payable).sum();
                if (i % 200_000 == 0) {
                    System.out.printf("%,d orders processed, heap in use %d MB%n", i, (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024);
                }
            }
        }
        System.out.printf("done 1,000,000 orders, total %,d dong%n", revenue);
    }
}
