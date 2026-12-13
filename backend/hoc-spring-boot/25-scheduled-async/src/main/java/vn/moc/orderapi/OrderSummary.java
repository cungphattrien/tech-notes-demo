package vn.moc.orderapi;

import java.time.LocalDateTime;

// Projection: only what the list screen at the counter needs, without the item lines.
// An interface: Spring Data creates an object implementing it from the query result; the getter names match the field names of Order.
public interface OrderSummary {

    Long getId();

    String getCustomerName();

    OrderStatus getStatus();

    LocalDateTime getCreatedAt();

    String getCreatedBy();
}
