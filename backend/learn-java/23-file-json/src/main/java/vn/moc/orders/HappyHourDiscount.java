package vn.moc.orders;

import java.time.Clock;
import java.time.LocalTime;

// Happy hour: within the window [from, to) every order gets the percent discount.
// The current time comes from the Clock that is passed in (not by calling LocalTime.now() directly), so a test can set any time.
public class HappyHourDiscount implements DiscountRule {

    private final LocalTime from;
    private final LocalTime to;
    private final int percent;
    private final Clock clock;

    public HappyHourDiscount(LocalTime from, LocalTime to, int percent, Clock clock) {
        this.from = from;
        this.to = to;
        this.percent = percent;
        this.clock = clock;
    }

    @Override
    public long discount(Order order) {
        LocalTime now = LocalTime.now(clock);
        if (!now.isBefore(from) && now.isBefore(to)) {
            return order.discountableTotal() * percent / 100;
        }
        return 0;
    }
}
