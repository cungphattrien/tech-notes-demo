package vn.moc.orderapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DiscountService {

    private static final Logger log = LoggerFactory.getLogger(DiscountService.class);

    private final MocProperties.Discount rule;

    public DiscountService(MocProperties properties) {
        this.rule = properties.discount();
    }

    // Orders at or above the threshold get percent % off; any fraction below 1 dong is cut off.
    public long calculateDiscount(long totalAmount) {
        long discount = 0;
        if (totalAmount >= rule.threshold()) {
            discount = totalAmount * rule.percent() / 100;
        }
        log.debug("Total {} dong, rule: {}% off from {} dong: discount {}", totalAmount, rule.percent(), rule.threshold(), discount);
        return discount;
    }

    public MocProperties.Discount rule() {
        return rule;
    }
}
