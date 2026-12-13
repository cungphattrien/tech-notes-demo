package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

// Several threads share the order book and the stock. A multithreaded test cannot prove "it never fails" (a failure may be
// rare), but with 8 threads starting at the same moment, a version without synchronized is almost certain to fail (see the multithreading post).
class ConcurrencyTest {

    // Run the same job on 8 threads, release all 8 at the same moment, return the result of each thread.
    static <T> List<T> run8Threads(Callable<T> tasks) throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Callable<T>> list = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            list.add(() -> {
                startLatch.await();
                return tasks.call();
            });
        }
        try (ExecutorService group = Executors.newFixedThreadPool(8)) {
            List<Future<T>> future = new ArrayList<>();
            for (Callable<T> c : list) {
                future.add(group.submit(c));
            }
            startLatch.countDown();
            List<T> result = new ArrayList<>();
            for (Future<T> f : future) {
                result.add(f.get());           // rethrow the exception if that thread failed
            }
            return result;
        }
    }

    @Test
    void eightThreadsReceiveOrdersWithoutLossOrDuplicateCodes() throws Exception {
        DailyOrderBook book = new DailyOrderBook();

        run8Threads(() -> {
            for (int i = 0; i < 2_500; i++) {
                book.receive(new Order("Customer " + i));
            }
            return null;
        });

        assertEquals(20_000, book.orderCount());
        assertEquals(20_000, book.ordersWaitingForPrep());
        Set<Long> code = new HashSet<>();
        Optional<Long> nextId;
        while ((nextId = book.nextToPrepare()).isPresent()) {
            code.add(nextId.get());
        }
        assertEquals(20_000, code.size());       // no code is issued twice
    }

    @Test
    void stockNeverOversold() throws Exception {
        Inventory stock = new Inventory();
        stock.imported("banh-chuoi", 50);

        List<Integer> taken = run8Threads(() -> {
            int count = 0;
            for (int i = 0; i < 100; i++) {
                if (stock.takeOne("banh-chuoi")) {
                    count++;
                }
            }
            return count;
        });

        assertEquals(50, taken.stream().mapToInt(Integer::intValue).sum());   // 800 tries, exactly 50 succeed
        assertEquals(0, stock.child("banh-chuoi"));
    }

    @Test
    void itemNotStockedCannotBeTaken() {
        assertFalse(new Inventory().takeOne("tra-sua"));
    }
}
