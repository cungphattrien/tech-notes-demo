package vn.moc.orders;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;

// Wiring the parts together: Factory (Menu) creates items, Builder creates the delivery order, Strategy chooses the discount and the print order.
public class App {
    public static void main(String[] args) {
        // A fixed clock at 10:00 (outside happy hour) so every run gives the same result. The real shop uses Clock.systemDefaultZone().
        ZoneId vn = ZoneId.of("Asia/Ho_Chi_Minh");
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 12, 3, 10, 0).atZone(vn).toInstant(), vn);

        // A Strategy written as a lambda: the birthday promotion takes 20,000 off, never more than the discountable part.
        DiscountRule birthday = order -> Math.min(20_000, order.discountableTotal());
        DiscountRule todayPromotion = new BestOfDiscount(
                ThresholdDiscount.DEFAULT,
                new RegularCustomerDiscount(Set.of("Lan", "Hùng"), 5),
                new HappyHourDiscount(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, clock),
                birthday);

        Menu menu = Menu.ofMocShop();

        Order order = Order.forCustomer("Hùng")
                .rule(todayPromotion)
                .deliveryAddress("12 Lý Thường Kiệt, Quận 10")
                .phone("0901234567")
                .note("Ít đá, gọi trước khi tới")
                .build();
        order.addItem(menu.pick("banh-mi-que"), 2);
        order.addItem(menu.pick("tra-dao", Option.ICE, Option.TAPIOCA), 2);
        order.addItem(menu.pick("ca-phe-den", Option.ICE), 1);

        System.out.print(new ReceiptPrinter(ReceiptPrinter.PRICIEST_FIRST).in(order));
    }
}
