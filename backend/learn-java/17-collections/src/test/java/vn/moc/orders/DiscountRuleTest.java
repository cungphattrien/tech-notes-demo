package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DiscountRuleTest {

    static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");

    static Clock clockAt(int hour, int minute) {
        return Clock.fixed(LocalDateTime.of(2026, 12, 2, hour, minute).atZone(VN).toInstant(), VN);
    }

    static HappyHourDiscount happyHourAt(int hour, int minute) {
        return new HappyHourDiscount(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, clockAt(hour, minute));
    }

    static Order orderOf(String customer, DiscountRule rule, Sellable sellable, int quantity) {
        Order order = new Order(customer, rule);
        order.addItem(sellable, quantity);
        return order;
    }

    static final Drink ICED_PEACH_TEA = new Drink(3, "Trà đào", 45_000, Option.ICE);   // 48.000
    static final Drink COFFEE = new Drink(1, "Cà phê sữa", 35_000);

    // Every DiscountRule implementation in the main code. Add a new one here and the contract is checked automatically.
    static List<DiscountRule> rules() {
        return List.of(
                ThresholdDiscount.DEFAULT,
                new RegularCustomerDiscount(Set.of("Lan"), 5),
                happyHourAt(15, 0),
                new FixedDiscount(50_000),
                new BestOfDiscount(ThresholdDiscount.DEFAULT, new FixedDiscount(50_000)),
                DiscountRule.NO_DISCOUNT,
                order -> Math.min(20_000, order.discountableTotal()));   // a strategy written as a lambda (birthday)
    }

    static Stream<Arguments> ruleAndOrder() {
        return rules().stream().flatMap(r -> Stream.of(
                Arguments.of(r, orderOf("Lan", r, COFFEE, 1)),             // small order 35,000
                Arguments.of(r, orderOf("Lan", r, new Voucher(100_000), 1)),  // vouchers only
                Arguments.of(r, orderOf("Lan", r, ICED_PEACH_TEA, 3))));       // big order 144,000
    }

    // Liskov: whichever rule is plugged into Order must keep 0 <= discount <= discountable part.
    @ParameterizedTest
    @MethodSource("ruleAndOrder")
    void everyRuleKeepsTheContract(DiscountRule rule, Order order) {
        long discount = rule.discount(order);

        assertTrue(discount >= 0, "negative discount: " + discount);
        assertTrue(discount <= order.discountableTotal(), "discount " + discount + " > discountable part " + order.discountableTotal());
        assertTrue(order.payable() >= 0, "negative payable: " + order.payable());
    }

    @Test
    void happyHourIsExactAtTheBoundary() {
        Order order = new Order("Mai");
        order.addItem(ICED_PEACH_TEA, 3);   // 144.000

        assertEquals(0, happyHourAt(13, 59).discount(order));
        assertEquals(28_800, happyHourAt(14, 0).discount(order));
        assertEquals(28_800, happyHourAt(15, 59).discount(order));
        assertEquals(0, happyHourAt(16, 0).discount(order));
    }

    @Test
    void regularAndHappyHourGetsTheLargest() {
        DiscountRule today = new BestOfDiscount(ThresholdDiscount.DEFAULT, new RegularCustomerDiscount(Set.of("Lan"), 5),
                happyHourAt(15, 0));

        assertEquals(28_800, orderOf("Lan", today, ICED_PEACH_TEA, 3).discount());   // 20%, not 5%
    }

    @Test
    void fixedDiscountNeverExceedsOrderAmount() {
        Order order = orderOf("Mai", new FixedDiscount(50_000), COFFEE, 1);

        assertEquals(35_000, order.discount());
        assertEquals(0, order.payable());
    }

    @Test
    void receiptOnlyReadsOrderAndNeverRecalculates() {
        Order order = orderOf("Mai", DiscountRule.NO_DISCOUNT, COFFEE, 2);

        String receipt = new ReceiptPrinter().in(order);

        assertTrue(receipt.contains("Customer: Mai"));
        assertTrue(receipt.contains("2 x Cà phê sữa"));
        assertTrue(receipt.contains("70000"));
    }

    @Test
    void waitTimeAddsPrepMinutesOfEachItem() {
        assertEquals(4 + 3 + 1, PrepTimeEstimator.waitMinutes(List.of(ICED_PEACH_TEA, COFFEE, new Pastry(4, "Bánh mì que", 15_000))));
    }
}
