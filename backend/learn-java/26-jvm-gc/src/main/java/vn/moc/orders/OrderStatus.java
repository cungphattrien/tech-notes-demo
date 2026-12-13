package vn.moc.orders;

import java.util.EnumSet;
import java.util.Set;

// The order status (names follow backend/DOMAIN.md). An enum: a FIXED set of values, and the compiler knows all of them,
// a typo is a compile error, not a strange string slipping into the system.
public enum OrderStatus {
    NEW("New"),
    PAID("Paid"),
    DONE("Done"),
    CANCELLED("Cancelled");

    // An enum also has fields, constructors and methods like a class.
    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String description() {
        return description;
    }

    // The statuses an order may move to. A switch expression on an enum: a missing case is a compile error.
    // EnumSet: a Set made for enums, compact and fast, iterates in declaration order.
    public Set<OrderStatus> next() {
        return switch (this) {
            case NEW -> EnumSet.of(PAID, CANCELLED);
            case PAID -> EnumSet.of(DONE, CANCELLED);
            case DONE, CANCELLED -> EnumSet.noneOf(OrderStatus.class);   // done or cancelled never changes again
        };
    }

    // A paid order: counts toward revenue. A new unpaid order or a cancelled order does not count.
    public boolean paid() {
        return this == PAID || this == DONE;
    }

    public boolean canMoveTo(OrderStatus newStatus) {
        return next().contains(newStatus);
    }
}
