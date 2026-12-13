package vn.moc.orders.experiments;

// The preparation thread runs until told "closing time". The main thread sets the flag after 100 ms.
public class TryVolatile {

    static boolean closingTime = false;              // try adding volatile here and run again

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
        prepare.join(2000);                        // wait at most 2 seconds
        System.out.println("after 2 seconds, is the preparation thread still running? " + prepare.isAlive());
        System.exit(0);                           // stop the whole program, even if the other thread is still running
    }
}
