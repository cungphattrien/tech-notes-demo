package vn.moc.orders;

// One item line in the JSON file. Only data to store, separate from OrderLine (the business class).
public record LineJson(String code, String name, int quantity, long unitPrice, boolean discountable) {
}
