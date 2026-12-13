package vn.moc.orders;

public class OrderCalculator {
    static final long DISCOUNT_THRESHOLD = 100_000;
    static final int DISCOUNT_PERCENT = 10;

    public static long calculateTotal(int[] quantity, long[] unitPrice) {
        long total = 0;
        for (int i = 0; i < quantity.length; i++) {
            total += quantity[i] * unitPrice[i];
        }
        return total;
    }

    public static long calculateDiscount(long totalAmount) {
        if (totalAmount >= DISCOUNT_THRESHOLD) {
            return totalAmount * DISCOUNT_PERCENT / 100;
        }
        return 0;
    }
}
