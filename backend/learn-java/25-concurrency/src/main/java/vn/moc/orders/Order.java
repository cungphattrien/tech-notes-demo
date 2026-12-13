package vn.moc.orders;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// One order: the customer name, the discount rule, delivery info (if any) and the item lines.
public class Order {
    private final String customerName;
    private final List<OrderLine> lines = new ArrayList<>();
    private final DiscountRule rule;
    private final String deliveryAddress;      // null: the customer eats in the shop
    private final String phone;     // null: the customer eats in the shop
    private final String note;          // null: no note
    private OrderStatus status = OrderStatus.NEW;   // not final: only changed through moveTo(...)
    // When the order was placed: one INSTANT on the time line (Instant), independent of any machine's time zone.
    // null: the order has not entered the book. Convert to Vietnam time only when displaying or when working out "which day", "what hour".
    private Instant placedAt;

    // Keep the old constructor: an order that says nothing about promotions uses the default rule (10% off from 100,000).
    public Order(String customerName) {
        this(customerName, ThresholdDiscount.DEFAULT);
    }

    // Order depends on the DiscountRule interface, not on any specific rule.
    public Order(String customerName, DiscountRule rule) {
        this(customerName, rule, null, null, null);
    }

    // private: an order with delivery can only be created through the Builder, where the fields that go together are checked.
    private Order(String customerName, DiscountRule rule, String deliveryAddress, String phone, String note) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        this.customerName = NameNormalizer.name(customerName);   // "  Lan  " is stored as "Lan"
        this.rule = rule;
        this.deliveryAddress = deliveryAddress;
        this.phone = phone;
        this.note = note;
    }

    // The Builder's starting point: only the customer name is required, everything else is set by name.
    public static Builder forCustomer(String customerName) {
        return new Builder(customerName);
    }

    public static class Builder {
        private final String customerName;
        private DiscountRule rule = ThresholdDiscount.DEFAULT;
        private String deliveryAddress;
        private String phone;
        private String note;

        private Builder(String customerName) {
            this.customerName = customerName;
        }

        public Builder rule(DiscountRule rule) {
            this.rule = rule;
            return this;              // returns the builder itself so calls can be chained
        }

        public Builder deliveryAddress(String deliveryAddress) {
            this.deliveryAddress = NameNormalizer.name(deliveryAddress);
            return this;
        }

        // Normalise, then validate right when assigning: "090 123 4567" and "+84 90 123 4567" both become "0901234567".
        public Builder phone(String phone) {
            this.phone = NameNormalizer.phone(phone);
            return this;
        }

        public Builder note(String note) {
            this.note = note;
            return this;
        }

        // Check the rules that involve SEVERAL fields at once, then create the Order.
        public Order build() {
            if ((deliveryAddress == null) != (phone == null)) {
                throw new IllegalStateException("A delivery order needs both an address and a phone number");
            }
            return new Order(customerName, rule, deliveryAddress, phone, note);
        }
    }

    // Accepts anything sellable: items, vouchers... Order does not need to know what it is.
    public void addItem(Sellable sellable, int quantity) {
        lines.add(new OrderLine(sellable, quantity));
    }

    public String getCustomerName() {
        return customerName;
    }

    public boolean isDelivery() {
        return deliveryAddress != null;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getPhone() {
        return phone;
    }

    public String getNote() {
        return note;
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

    // The total of the discountable lines (vouchers are not counted).
    public long discountableTotal() {
        long total = 0;
        for (OrderLine line : lines) {
            if (line.isDiscountable()) {
                total += line.lineTotal();
            }
        }
        return total;
    }

    public long discount() {
        return rule.discount(this);
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    // Record the placed time once (when entering the book, or when reading back from a file). If it already has a time, do not overwrite it.
    public void recordPlacedAt(Instant clockAt) {
        if (placedAt == null) {
            placedAt = clockAt;
        }
    }

    public OrderStatus getStatus() {
        return status;
    }

    // Change status by the rules of OrderStatus; a wrong move (for example DONE -> CANCELLED) fails right away.
    public void moveTo(OrderStatus newStatus) {
        if (!status.canMoveTo(newStatus)) {
            throw new IllegalStateException("Cannot move the order from " + status + " to " + newStatus);
        }
        status = newStatus;
    }

    // Go from NEW to the target status by the rules (NEW -> PAID -> DONE, NEW -> CANCELLED).
    // Used when rebuilding an order from a file: the file only records the final status, not the steps.
    public void goTo(OrderStatus target) {
        switch (target) {
            case NEW -> { }
            case PAID -> moveTo(OrderStatus.PAID);
            case DONE -> {
                moveTo(OrderStatus.PAID);
                moveTo(OrderStatus.DONE);
            }
            case CANCELLED -> moveTo(OrderStatus.CANCELLED);
        }
    }

    public long payable() {
        return totalAmount() - discount();
    }
}
