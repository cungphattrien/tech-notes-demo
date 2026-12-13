package vn.moc.orders.experiments;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

// Exactly 1 seasonal peach tea is left. The bar and the ordering page press "order" at the same time. Repeat many times and count how often it is oversold
// (both customers are told "order placed" for a single cup).
public class TryOversell {

    // An unlocked stock. taskInBetweenMs: the time between checking "is any left" and subtracting one
    // (in real life it is writing the order to a database, a network call...). 0 ms is a stock exactly like Inventory, only without synchronized.
    static class UnlockedStock {
        final Map<String, Integer> remaining = new HashMap<>();
        final long taskInBetweenMs;

        UnlockedStock(long taskInBetweenMs) {
            this.taskInBetweenMs = taskInBetweenMs;
            remaining.put("tra-dao-mua", 1);
        }

        boolean takeOne(String code) {
            int child = remaining.getOrDefault(code, 0);
            if (child <= 0) {
                return false;
            }
            sleep(taskInBetweenMs);
            remaining.put(code, child - 1);
            return true;
        }
    }

    // The same work in between, but the whole method is synchronized: the check step and the subtract step cannot be cut into.
    static class LockedStock extends UnlockedStock {
        LockedStock(long taskInBetweenMs) {
            super(taskInBetweenMs);
        }

        @Override
        synchronized boolean takeOne(String code) {
            return super.takeOne(code);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("no lock, no work in between: oversold " + cases(() -> new UnlockedStock(0), 10_000) + "/10000 runs");
        System.out.println("no lock, 1 ms of work in between:     oversold " + cases(() -> new UnlockedStock(1), 1_000) + "/1000 runs");
        System.out.println("synchronized, 1 ms of work in between: oversold " + cases(() -> new LockedStock(1), 1_000) + "/1000 runs");
    }

    interface StockFactory {
        UnlockedStock build();
    }

    static int cases(StockFactory createStock, int times) throws InterruptedException {
        int oversell = 0;
        for (int lan = 0; lan < times; lan++) {
            UnlockedStock stock = createStock.build();
            CountDownLatch startLatch = new CountDownLatch(1);   // hold the two threads back, then release them at the same moment
            boolean[] allowed = new boolean[2];
            Thread counter = new Thread(() -> {
                awaitStart(startLatch);
                allowed[0] = stock.takeOne("tra-dao-mua");
            });
            Thread web = new Thread(() -> {
                awaitStart(startLatch);
                allowed[1] = stock.takeOne("tra-dao-mua");
            });
            counter.start();
            web.start();
            startLatch.countDown();
            counter.join();
            web.join();
            if (allowed[0] && allowed[1]) {
                oversell++;
            }
        }
        return oversell;
    }

    static void awaitStart(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void sleep(long ms) {
        if (ms == 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
