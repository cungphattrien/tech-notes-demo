package vn.moc.orders.experiments;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import vn.moc.orders.Order;
import vn.moc.orders.DailyOrderBook;

// The bar and the ordering page each put 10,000 orders into the book. Expected 20,000 orders, codes from 1 to 20,000.
public class TryConcurrentReceive {

    // The "receive order" part of the previous post's order book, without synchronized yet.
    static class UnlockedOrderBook {
        final Map<Long, Order> byCode = new LinkedHashMap<>();
        final Deque<Long> waitingForPrep = new ArrayDeque<>();
        long nextCode = 1;

        long receive(Order order) {
            long code = nextCode++;
            byCode.put(code, order);
            waitingForPrep.addLast(code);
            return code;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        for (int lan = 1; lan <= 3; lan++) {
            UnlockedOrderBook book = new UnlockedOrderBook();
            String error = runAndCatch(book::receive);
            System.out.println("no lock, run " + lan + ": " + book.byCode.size() + " orders in the book, next code "
                    + book.nextCode + ", queue " + book.waitingForPrep.size() + error);
        }
        DailyOrderBook book = new DailyOrderBook();
        String error = runAndCatch(book::receive);
        System.out.println("DailyOrderBook (synchronized): " + book.orderCount() + " orders, queue " + book.ordersWaitingForPrep() + error);
    }

    interface Receiver {
        long receive(Order order);
    }

    static String runAndCatch(Receiver book) throws InterruptedException {
        String[] error = {""};
        Runnable tasks = () -> {
            try {
                for (int i = 0; i < 10_000; i++) {
                    book.receive(new Order("Customer " + i));
                }
            } catch (RuntimeException e) {
                error[0] = ", error: " + e;
            }
        };
        Thread counter = new Thread(tasks);
        Thread web = new Thread(tasks);
        counter.start();
        web.start();
        counter.join();
        web.join();
        return error[0];
    }
}
