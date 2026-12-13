package vn.moc.orders.experiments;

import java.util.HashSet;
import java.util.Set;
import vn.moc.orders.BestSellerCombo;
import vn.moc.orders.BestSeller;

// Record: what Java generates, the compact constructor, and the trap of a component that is a modifiable collection.
public class TryRecord {

    // A "naive" record: does not copy the Set when created.
    record UncopiedCombo(Set<String> item, int orderCount) {
    }

    public static void main(String[] args) {
        BestSeller a = new BestSeller("Trà đào", 3);
        BestSeller b = new BestSeller("Trà đào", 3);
        System.out.println("toString: " + a);
        System.out.println("a.equals(b): " + a.equals(b) + ", same hashCode: " + (a.hashCode() == b.hashCode())
                + ", a == b: " + (a == b));
        System.out.println("Read: " + a.name() + " sold " + a.quantity());
        try {
            new BestSeller("Trà đào", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("new BestSeller(\"Trà đào\", 0): " + e.getMessage());
        }

        Set<String> item = new HashSet<>(Set.of("Trà đào", "Bánh mì que"));
        UncopiedCombo uncopied = new UncopiedCombo(item, 2);
        BestSellerCombo copied = new BestSellerCombo(item, 2);
        Set<UncopiedCombo> counted = new HashSet<>(Set.of(uncopied));

        item.add("Cà phê sữa");      // other code changes the original Set after the record was created
        System.out.println("Without copy: " + uncopied + ", still found in the HashSet: " + counted.contains(uncopied));
        System.out.println("With copy:    " + copied);
        try {
            copied.item().add("Bạc xỉu");
        } catch (UnsupportedOperationException e) {
            System.out.println("copied.mon().add(...): " + e.getClass().getSimpleName());
        }
    }
}
