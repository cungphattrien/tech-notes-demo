package vn.moc.orders;

import java.util.List;

// Several rules at once: the customer gets the most favourable one (they do not add up).
// It is itself a DiscountRule, so Order does not know whether it uses one rule or many.
public class BestOfDiscount implements DiscountRule {

    private final List<DiscountRule> rules;

    public BestOfDiscount(DiscountRule... rules) {
        this.rules = List.of(rules);
    }

    @Override
    public long discount(Order order) {
        long largest = 0;
        for (DiscountRule r : rules) {
            largest = Math.max(largest, r.discount(order));
        }
        return largest;
    }
}
