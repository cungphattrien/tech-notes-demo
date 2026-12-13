package vn.moc.orderapi;

// Order status, stored in the orders.status column as text ('NEW', 'PAID', ...).
public enum OrderStatus {
    NEW, PAID, DONE, CANCELLED
}
