package vn.moc.orderapi.dto;

// One item line in the returned JSON. id is the id of the line (so the client can change the quantity or delete exactly that line).
public record OrderLineResponse(long id, long menuItemId, String name, int quantity, long unitPrice, long lineTotal) {
}
