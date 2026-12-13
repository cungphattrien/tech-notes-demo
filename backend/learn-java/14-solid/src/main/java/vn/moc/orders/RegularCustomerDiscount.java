package vn.moc.orders;

import java.util.Set;

// A regular customer (on the list) gets the percent discount on every order.
public class RegularCustomerDiscount implements DiscountRule {

    private final Set<String> regulars;
    private final int percent;

    public RegularCustomerDiscount(Set<String> regulars, int percent) {
        this.regulars = Set.copyOf(regulars);
        this.percent = percent;
    }

    @Override
    public long discount(Order order) {
        if (regulars.contains(order.getCustomerName())) {
            return order.discountableTotal() * percent / 100;
        }
        return 0;
    }
}
