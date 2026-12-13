package vn.moc.orderapi.dto;

// One item line in the returned JSON: with the item name and line total added, which the client needs to display.
public record OrderLineResponse(long menuItemId, String name, int quantity, long unitPrice, long lineTotal) {
}
