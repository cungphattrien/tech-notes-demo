package vn.moc.orders;

import java.util.HashSet;
import java.util.Set;

// A regular customer (on the list) gets the percent discount on every order.
// Compare by the normalised key (NameNormalizer.compareKey): "lan", "Lan " and "Lan" are the same customer.
public class RegularCustomerDiscount implements DiscountRule {

    private final Set<String> regulars;
    private final int percent;

    public RegularCustomerDiscount(Set<String> regulars, int percent) {
        Set<String> key = new HashSet<>();
        for (String name : regulars) {
            key.add(NameNormalizer.compareKey(name));
        }
        this.regulars = Set.copyOf(key);
        this.percent = percent;
    }

    @Override
    public long discount(Order order) {
        if (regulars.contains(NameNormalizer.compareKey(order.getCustomerName()))) {
            return order.discountableTotal() * percent / 100;
        }
        return 0;
    }
}
