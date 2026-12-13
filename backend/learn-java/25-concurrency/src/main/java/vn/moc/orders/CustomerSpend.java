package vn.moc.orders;

// One customer and the total that customer paid during the day. customerKey is the normalised name (NameNormalizer.compareKey).
public record CustomerSpend(String customerKey, long totalAmount) {
}
