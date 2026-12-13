package vn.moc.orders.experiments;

import vn.moc.orders.Order;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;

// Put 200,000 orders into the book and stand still for 60 seconds, so there is time to use jcmd to see what the heap holds.
public class TryHoldMemory {

    public static void main(String[] args) throws InterruptedException {
        Menu menu = Menu.ofMocShop();
        DailyOrderBook book = new DailyOrderBook();
        for (int i = 1; i <= 200_000; i++) {
            Order order = new Order("Customer " + i);
            order.addItem(menu.pick("ca-phe-sua"), 1);
            book.receive(order);
        }
        System.out.println("already have " + book.orderCount() + " orders, PID " + ProcessHandle.current().pid() + ", waiting 60 seconds");
        Thread.sleep(60_000);
    }
}
