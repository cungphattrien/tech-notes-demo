package vn.moc.orders.experiments;

// Two threads each increase one counter 100,000 times. Expected 200,000.
public class TryCountAdding {

    static int orderCount = 0;

    public static void main(String[] args) throws InterruptedException {
        for (int lan = 1; lan <= 3; lan++) {
            orderCount = 0;
            Thread counter = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    orderCount++;
                }
            });
            Thread web = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    orderCount++;
                }
            });
            counter.start();
            web.start();
            counter.join();          // wait for the threads to finish
            web.join();
            System.out.println("run " + lan + ": " + orderCount);
        }
    }
}
