package vn.moc.orderapi;

import java.util.List;

// A page of orders by cursor. next is the cursor to ask for the next page; null means there are no more orders.
public record OrderPage(List<OrderSummary> content, String next) {
}
