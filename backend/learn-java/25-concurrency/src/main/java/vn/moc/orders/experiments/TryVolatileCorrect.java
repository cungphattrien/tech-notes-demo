package vn.moc.orders.experiments;

// Like TryVolatile, but the flag is volatile: every read sees the latest write by another thread.
public class TryVolatileCorrect {

    static volatile boolean closingTime = false;

    public static void main(String[] args) throws InterruptedException {
        Thread prepare = new Thread(() -> {
            long cups = 0;
            while (!closingTime) {
                cups++;
            }
            System.out.println("preparation stopped after " + cups + " rounds");
        });
        prepare.start();
        Thread.sleep(100);
        closingTime = true;
        System.out.println("set closingTime = true");
        prepare.join(2000);
        System.out.println("after 2 seconds, is the preparation thread still running? " + prepare.isAlive());
    }
}
