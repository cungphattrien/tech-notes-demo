package vn.moc.orders.experiments;

import vn.moc.orders.Order;
import vn.moc.orders.DiscountRule;

// A voucher that takes a fixed amount off. This version BREAKS the contract of DiscountRule: it does not cap at the order amount.
public class BrokenFixedDiscount implements DiscountRule {

    private final long amount;

    public BrokenFixedDiscount(long amount) {
        this.amount = amount;
    }

    @Override
    public long discount(Order order) {
        return amount;
    }
}
