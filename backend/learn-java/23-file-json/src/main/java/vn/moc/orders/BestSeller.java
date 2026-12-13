package vn.moc.orders;

// One row of the best-seller table. A record: Java generates the constructor, the two reading methods name() and quantity(),
// equals, hashCode and toString from exactly these two components. Every field is final, there are no setters.
public record BestSeller(String name, int quantity) {

    // Compact constructor: write only the validation, Java assigns the fields afterwards.
    public BestSeller {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0: " + quantity);
        }
    }
}
