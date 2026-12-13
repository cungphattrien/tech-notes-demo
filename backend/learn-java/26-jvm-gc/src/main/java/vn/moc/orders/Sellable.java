package vn.moc.orders;

// Everything the shop can sell and print on the receipt: items, gift vouchers, and later combos.
// An interface only says "what it can do", not "what it is", and holds no data.
public interface Sellable {

    // The code printed on the receipt, for example "MON-3" or "VOUCHER-100000".
    String code();

    String description();

    long unitPrice();

    // Default method: provides a default implementation, and a class that needs something else overrides it.
    // Adding this method to the interface does not break any class that implements it.
    default boolean discountable() {
        return true;
    }
}
