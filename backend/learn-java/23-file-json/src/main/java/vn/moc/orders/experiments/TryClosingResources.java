package vn.moc.orders.experiments;

import java.util.Arrays;

// A resource must be closed after use (a file, a database connection, a printer...). Three ways to write it, three results.
public class TryClosingResources {

    // A fake receipt printer: print() fails because it is out of paper; close() may fail too because of a paper jam.
    static class Printer implements AutoCloseable {
        private final boolean jamOnClose;

        Printer(boolean jamOnClose) {
            this.jamOnClose = jamOnClose;
            System.out.println("  open printer");
        }

        void in(String receipt) {
            throw new IllegalStateException("out of paper while printing " + receipt);
        }

        @Override
        public void close() {
            System.out.println("  close printer");
            if (jamOnClose) {
                throw new IllegalStateException("paper jam on close");
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("1) Call close() at the end of the try block:");
        try {
            Printer machine = new Printer(false);
            machine.in("order 1");
            machine.close();                       // never reaches this line
        } catch (IllegalStateException e) {
            System.out.println("  error: " + e.getMessage());
        }

        System.out.println("2) Close in finally, close() also fails:");
        try {
            Printer machine = new Printer(true);
            try {
                machine.in("order 2");
            } finally {
                machine.close();
            }
        } catch (IllegalStateException e) {
            System.out.println("  error: " + e.getMessage() + ", suppressed: " + e.getSuppressed().length);
        }

        System.out.println("3) try-with-resources, close() also fails:");
        try (Printer machine = new Printer(true)) {
            machine.in("order 3");
        } catch (IllegalStateException e) {
            System.out.println("  error: " + e.getMessage() + ", suppressed: "
                    + Arrays.stream(e.getSuppressed()).map(Throwable::getMessage).toList());
        }
    }
}
