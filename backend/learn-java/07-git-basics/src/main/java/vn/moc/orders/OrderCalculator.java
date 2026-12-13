package vn.moc.orders;

public class OrderCalculator {
    static final long DISCOUNT_THRESHOLD = 100_000;
    static final int DISCOUNT_PERCENT = 10;

    // Add up the amount of each order line. The two arrays must have the same length: line i has quantity[i] and unitPrice[i].
    public static long calculateTotal(int[] quantity, long[] unitPrice) {
        if (quantity.length != unitPrice.length) {
            throw new IllegalArgumentException(
                    "There are " + quantity.length + " quantities but " + unitPrice.length + " unit prices");
        }
        long total = 0;
        for (int i = 0; i < quantity.length; i++) {
            total += quantity[i] * unitPrice[i];
        }
        return total;
    }

    // An order of 100,000 dong or more gets a 10% discount, calculated on the whole order total.
    public static long calculateDiscount(long totalAmount) {
        if (totalAmount >= DISCOUNT_THRESHOLD) {
            return totalAmount * DISCOUNT_PERCENT / 100;
        }
        return 0;
    }
}
