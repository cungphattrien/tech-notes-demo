package vn.moc.orders;

import org.apache.commons.lang3.StringUtils;

// The ONLY job of this class: turn an Order into text on the receipt.
// Order takes care of the amounts, ReceiptPrinter takes care of the layout. Changing the receipt layout does not touch Order, changing the calculation does not touch this.
public class ReceiptPrinter {

    private static final int EMPTY = 64;

    public String in(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append(StringUtils.center(" BILL - QUAN MOC ", EMPTY, '=')).append('\n');
        sb.append("Customer: ").append(order.getCustomerName()).append('\n');
        for (OrderLine line : order.getLines()) {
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
