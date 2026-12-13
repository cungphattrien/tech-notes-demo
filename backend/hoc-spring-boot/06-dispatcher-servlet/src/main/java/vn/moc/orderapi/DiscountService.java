package vn.moc.orderapi;

import org.springframework.stereotype.Service;

@Service
public class DiscountService {

    private final MocProperties.Discount rule;

    public DiscountService(MocProperties properties) {
        this.rule = properties.discount();
    }

    // Orders at or above the threshold get percent % off; any fraction below 1 dong is cut off.
    public long calculateDiscount(long totalAmount) {
        if (totalAmount >= rule.threshold()) {
            return totalAmount * rule.percent() / 100;
        }
        return 0;
    }

    public MocProperties.Discount rule() {
        return rule;
    }
}
