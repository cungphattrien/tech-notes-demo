package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Prepare 8 cups, each taking 500 ms (simulated with sleep: waiting time for the machine, no CPU used).
// Three ways: one thread working one after another, a pool of 4 threads, and virtual threads (Java 21+).
public class TryPreparation {

    static String prep(int cup) throws InterruptedException {
        Thread.sleep(500);
        return "cup " + cup + " (" + threadName() + ")";
    }

    static String threadName() {
        Thread t = Thread.currentThread();
        return t.isVirtual() ? "virtual " + t.threadId() : t.getName();
    }

    public static void main(String[] args) throws Exception {
        List<Callable<String>> tasks = new ArrayList<>();
        for (int cup = 1; cup <= 8; cup++) {
            int book = cup;
            tasks.add(() -> prep(book));
        }

        long begin = System.nanoTime();
        for (Callable<String> task : tasks) {
            task.call();
        }
        System.out.println("one after another:  " + (System.nanoTime() - begin) / 1_000_000 + " ms");

        // try-with-resources: since Java 19, ExecutorService is AutoCloseable; close() waits for all work to finish and then shuts it down.
        try (ExecutorService group = Executors.newFixedThreadPool(4)) {
            begin = System.nanoTime();
            List<Future<String>> result = group.invokeAll(tasks);       // hand out everything, wait for everything
            System.out.println("pool of 4 threads:  " + (System.nanoTime() - begin) / 1_000_000 + " ms, "
                    + result.get(0).get() + ", " + result.get(4).get());
        }

        try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            begin = System.nanoTime();
            List<Future<String>> result = virtualExecutor.invokeAll(tasks);
            System.out.println("virtual thread:     " + (System.nanoTime() - begin) / 1_000_000 + " ms, "
                    + result.get(0).get() + ", " + result.get(7).get());
        }

        // Forgetting to shut down a thread pool you created: its threads are not daemon threads, so the program cannot end.
        ExecutorService forgotToClose = Executors.newFixedThreadPool(2);
        forgotToClose.submit(() -> prep(9));
        System.out.println("main finished, but the thread pool forgotToClose is still alive...");
    }
}
