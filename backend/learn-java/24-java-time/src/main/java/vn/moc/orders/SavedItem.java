package vn.moc.orders;

// An item read back from the file: only the code, description, unit price and discount flag saved at order time remain.
// A record can implement an interface: the accessors code(), description(), unitPrice(), discountable() match the method names of Sellable exactly.
// An order read back keeps the PRICE AT ORDER TIME and does not ask the menu again (the menu may have changed prices since that day).
public record SavedItem(String code, String description, long unitPrice, boolean discountable) implements Sellable {
}
