package vn.moc.orders;

// A voucher takes a fixed amount off, but never more than the discountable part of the order: it keeps the contract.
public class FixedDiscount implements DiscountRule {

    private final long amount;

    public FixedDiscount(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Discount amount must be greater than 0: " + amount);
        }
        this.amount = amount;
    }

    @Override
    public long discount(Order order) {
        return Math.min(amount, order.discountableTotal());
    }
}
