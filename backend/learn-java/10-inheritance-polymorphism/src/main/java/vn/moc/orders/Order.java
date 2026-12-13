package vn.moc.orders;

import java.util.ArrayList;
import java.util.List;

// One order: the customer name and the item lines. Every change goes through a method of this class.
public class Order {
    private final String customerName;
    private final List<OrderLine> lines = new ArrayList<>();

    public Order(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        this.customerName = customerName;
    }

    public void addItem(MenuItem item, int quantity) {
        lines.add(new OrderLine(item, quantity));
    }

    public String getCustomerName() {
        return customerName;
    }

    // Returns a read-only copy: the outside can look at the lines but cannot add or remove any.
    public List<OrderLine> getLines() {
        return List.copyOf(lines);
    }

    public long totalAmount() {
        long total = 0;
        for (OrderLine line : lines) {
            total += line.lineTotal();
        }
        return total;
    }

    public long discount() {
        return OrderCalculator.calculateDiscount(totalAmount());
    }

    public long payable() {
        return totalAmount() - discount();
    }
}
