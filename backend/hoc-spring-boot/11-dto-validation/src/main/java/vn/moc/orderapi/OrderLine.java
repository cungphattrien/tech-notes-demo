package vn.moc.orderapi;

import jakarta.persistence.Embeddable;

// One item line of an order, matching one row of the order_lines table.
// unitPrice is the price at order time: a later price change does not change old orders.
@Embeddable
public record OrderLine(long menuItemId, int quantity, long unitPrice) {
}
