package vn.moc.orders;

import java.util.Set;

// One combo (the set of items ordered together) and the number of orders that have it.
// The item component is a Set: a record only makes the field final, it does NOT make the Set inside immutable.
// So the compact constructor copies it with Set.copyOf: whoever keeps the original Set and changes it does not affect the record.
public record BestSellerCombo(Set<String> item, int orderCount) {

    public BestSellerCombo {
        item = Set.copyOf(item);
        if (item.isEmpty()) {
            throw new IllegalArgumentException("A combo must have at least one item");
        }
    }
}
