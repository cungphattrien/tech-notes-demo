package vn.moc.orderapi.email;

// An event: an order has just been placed. OrderService publishes it; anyone interested (sending an email...) listens by themselves.
public record OrderPlaced(long orderId) {
}
