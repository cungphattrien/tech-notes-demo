package vn.moc.orders;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

// The ONLY place that wires the parts together: pick the discount rule, create the order, print the receipt.
// Order does not create its own rule; App decides and passes it in (dependency inversion).
public class App {
    public static void main(String[] args) {
        // A fixed clock at 15:00 so every run gives the same result. The real shop uses Clock.systemDefaultZone().
        ZoneId vn = ZoneId.of("Asia/Ho_Chi_Minh");
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 12, 2, 15, 0).atZone(vn).toInstant(), vn);

        DiscountRule todayPromotion = new BestOfDiscount(
                ThresholdDiscount.DEFAULT,
                new RegularCustomerDiscount(Set.of("Lan", "Hùng"), 5),
                new HappyHourDiscount(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, clock));

        Drink peachTea = new Drink(3, "Trà đào", 45_000, Option.ICE);
        Drink milkCoffee = new Drink(1, "Cà phê sữa", 35_000, Option.HOT);
        Pastry banhMiQue = new Pastry(4, "Bánh mì que", 15_000);

        Order order = new Order("Lan", todayPromotion);
        order.addItem(peachTea, 3);
        order.addItem(milkCoffee, 1);
        order.addItem(banhMiQue, 1);

        System.out.print(new ReceiptPrinter().in(order));
        System.out.println("Estimated waiting time: "
                + PrepTimeEstimator.waitMinutes(List.of(peachTea, peachTea, peachTea, milkCoffee, banhMiQue)) + " minutes");
    }
}
