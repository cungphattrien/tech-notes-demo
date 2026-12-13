package vn.moc.orders;

// The shop's old rule: an order at or above the threshold gets a percent discount on the discountable part of the order.
public class ThresholdDiscount implements DiscountRule {

    public static final ThresholdDiscount DEFAULT = new ThresholdDiscount(100_000, 10);

    private final long threshold;
    private final int percent;

    public ThresholdDiscount(long threshold, int percent) {
        this.threshold = threshold;
        this.percent = percent;
    }

    @Override
    public long discount(Order order) {
        long total = order.discountableTotal();
        if (total >= threshold) {
            return total * percent / 100;
        }
        return 0;
    }
}
