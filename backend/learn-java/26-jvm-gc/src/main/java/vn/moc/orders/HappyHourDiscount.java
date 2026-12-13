package vn.moc.orders;

import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;

// Happy hour: within the window [from, to) IN THE SHOP'S TIME, every order gets the percent discount.
// The current time comes from the Clock that is passed in (not by calling LocalTime.now() directly), so a test can set any time.
public class HappyHourDiscount implements DiscountRule {

    // The time zone of quán Mộc. The "14:00" of happy hour is 14:00 in Vietnam, wherever the server is.
    public static final ZoneId SHOP_HOURS = ZoneId.of("Asia/Ho_Chi_Minh");

    private final LocalTime from;
    private final LocalTime to;
    private final int percent;
    private final Clock clock;
    private final ZoneId zone;

    public HappyHourDiscount(LocalTime from, LocalTime to, int percent, Clock clock, ZoneId zone) {
        this.from = from;
        this.to = to;
        this.percent = percent;
        this.clock = clock;
        this.zone = zone;
    }

    // The old constructor: takes the time zone of the clock itself. Correct when the clock is on Vietnam time,
    // WRONG when the server runs on UTC (the java.time post). Kept so old code still compiles.
    public HappyHourDiscount(LocalTime from, LocalTime to, int percent, Clock clock) {
        this(from, to, percent, clock, clock.getZone());
    }

    @Override
    public long discount(Order order) {
        LocalTime now = LocalTime.ofInstant(clock.instant(), zone);
        if (!now.isBefore(from) && now.isBefore(to)) {
            return order.discountableTotal() * percent / 100;
        }
        return 0;
    }
}
