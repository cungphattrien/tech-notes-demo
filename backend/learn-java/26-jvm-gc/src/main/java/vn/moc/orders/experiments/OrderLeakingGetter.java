package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.List;
import vn.moc.orders.MenuItem;
import vn.moc.orders.OrderLine;

// Like Order, but getLines() returns the inner list directly. See TryEncapsulation.
public class OrderLeakingGetter {
    private final List<OrderLine> lines = new ArrayList<>();

    public void addItem(MenuItem item, int quantity) {
        lines.add(new OrderLine(item, quantity));
    }

    public List<OrderLine> getLines() {
        return lines; // exposes the inner list to the outside
    }

    public long totalAmount() {
        long total = 0;
        for (OrderLine line : lines) {
            total += line.lineTotal();
        }
        return total;
    }
}
