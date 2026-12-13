package vn.moc.orders.experiments;

import java.util.List;

// The wrong way for the letter I: one "complete" interface for everything sellable, including the bar's work.
// Voucher is forced to implement prepMinutes(), and can only throw an error.
public class FatInterface {

    interface FullItem {
        String description();

        long unitPrice();

        int prepMinutes();
    }

    record PeachTea() implements FullItem {
        public String description() { return "Trà đào"; }
        public long unitPrice() { return 45_000; }
        public int prepMinutes() { return 3; }
    }

    record FatVoucher(long faceValue) implements FullItem {
        public String description() { return "Voucher " + faceValue; }
        public long unitPrice() { return faceValue; }
        public int prepMinutes() { throw new UnsupportedOperationException("A voucher does not need preparation"); }
    }

    public static void main(String[] args) {
        List<FullItem> order = List.of(new PeachTea(), new FatVoucher(100_000), new PeachTea());
        int total = 0;
        for (FullItem m : order) {
            total += m.prepMinutes();            // the bar adds up the time for the whole order
        }
        System.out.println("Waiting time: " + total + " minutes");
    }
}
