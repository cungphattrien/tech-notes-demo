package vn.moc.orders.experiments;

import java.util.Objects;

// BestSeller written as a normal class, to compare with the BestSeller record (one declaration line plus validation).
// To be as complete as a record you must write it yourself: final fields, constructor, getters, equals, hashCode, toString.
public final class BestSellerClassStyle {

    private final String name;
    private final int quantity;

    public BestSellerClassStyle(String name, int quantity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0: " + quantity);
        }
        this.name = name;
        this.quantity = quantity;
    }

    public String name() {
        return name;
    }

    public int quantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BestSellerClassStyle other)) {
            return false;
        }
        return quantity == other.quantity && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, quantity);
    }

    @Override
    public String toString() {
        return "BestSellerClassStyle[ten=" + name + ", quantity=" + quantity + "]";
    }
}
