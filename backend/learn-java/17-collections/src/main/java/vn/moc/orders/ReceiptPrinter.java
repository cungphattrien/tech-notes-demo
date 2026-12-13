package vn.moc.orders;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

// The ONLY job of this class: turn an Order into text on the receipt.
// The order of the lines is a strategy (Comparator) passed in from outside: the bar wants the order they were added, the cashier wants expensive items first.
public class ReceiptPrinter {

    private static final int EMPTY = 64;

    // Keep the order the items were added: List.sort is stable, so two "equal" lines do not swap places.
    public static final Comparator<OrderLine> BY_ADDED_ORDER = (a, b) -> 0;
    public static final Comparator<OrderLine> PRICIEST_FIRST = Comparator.comparingLong(OrderLine::lineTotal).reversed();

    private final Comparator<OrderLine> sequence;

    public ReceiptPrinter() {
        this(BY_ADDED_ORDER);
    }

    public ReceiptPrinter(Comparator<OrderLine> sequence) {
        this.sequence = sequence;
    }

    public String in(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append(StringUtils.center(" BILL - QUAN MOC ", EMPTY, '=')).append('\n');
        sb.append("Customer: ").append(order.getCustomerName()).append('\n');
        if (order.isDelivery()) {
            sb.append("Deliver to: ").append(order.getDeliveryAddress()).append('\n');
            sb.append("Phone: ").append(order.getPhone()).append('\n');
        }
        if (order.getNote() != null) {
            sb.append("Note: ").append(order.getNote()).append('\n');
        }
        List<OrderLine> lines = new ArrayList<>(order.getLines());
        lines.sort(sequence);
        for (OrderLine line : lines) {
            sb.append(line(line.getQuantity() + " x " + line.getItemName(), String.valueOf(line.lineTotal())));
        }
        sb.append(StringUtils.repeat('-', EMPTY)).append('\n');
        sb.append(line("Total", String.valueOf(order.totalAmount())));
        sb.append(line("Discount", "-" + order.discount()));
        sb.append(line("To pay", String.valueOf(order.payable())));
        return sb.toString();
    }

    private String line(String left, String right) {
        return StringUtils.rightPad(left, EMPTY - 10) + StringUtils.leftPad(right, 10) + '\n';
    }
}
