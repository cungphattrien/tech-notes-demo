package vn.moc.orders.experiments;

import java.util.Arrays;
import vn.moc.orders.Order;
import vn.moc.orders.OrderStatus;
import vn.moc.orders.DailyOrderBook;

// The OrderStatus enum: fixed values, valueOf, ordinal, status transition rules and EnumMap.
public class TryEnum {

    public static void main(String[] args) {
        System.out.println("values(): " + Arrays.toString(OrderStatus.values()));
        for (OrderStatus s : OrderStatus.values()) {
            System.out.printf("  %-9s ordinal=%d, description=%s, next=%s%n", s, s.ordinal(), s.description(), s.next());
        }

        System.out.println("valueOf(\"DONE\"): " + OrderStatus.valueOf("DONE"));
        for (String wrong : new String[] {"done", "DONE "}) {
            try {
                OrderStatus.valueOf(wrong);
            } catch (IllegalArgumentException e) {
                System.out.println("valueOf(\"" + wrong + "\"): " + e.getMessage());
            }
        }

        DailyOrderBook book = new DailyOrderBook();
        Order lan = new Order("Lan");
        Order mai = new Order("Mai");
        Order hung = new Order("Hùng");
        book.receive(lan);
        book.receive(mai);
        book.receive(hung);
        lan.moveTo(OrderStatus.PAID);
        lan.moveTo(OrderStatus.DONE);
        mai.moveTo(OrderStatus.CANCELLED);
        try {
            lan.moveTo(OrderStatus.CANCELLED);
        } catch (IllegalStateException e) {
            System.out.println("Cancel Lan's order: " + e.getMessage());
        }
        System.out.println("Count by status: " + book.countByStatus());
    }
}
