package vn.moc.orders.experiments;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

// Three kinds of Set with the same data: customer names in the order they came to the shop one morning, one person came twice.
// All three drop duplicates; they only differ in the order when iterating.
public class TrySetOrder {

    public static void main(String[] args) {
        List<String> inArrivalOrder = List.of("Mai", "Lan", "Hùng", "Bảo", "Lan", "Châu", "An", "Mai");

        Set<String> hash = new HashSet<>(inArrivalOrder);
        Set<String> linked = new LinkedHashSet<>(inArrivalOrder);
        Set<String> tree = new TreeSet<>(inArrivalOrder);

        System.out.println("List         : " + inArrivalOrder + " (" + inArrivalOrder.size() + " elements)");
        System.out.println("HashSet      : " + hash + " (" + hash.size() + ")");
        System.out.println("LinkedHashSet: " + linked + " (" + linked.size() + ")");
        System.out.println("TreeSet      : " + tree + " (" + tree.size() + ")");

        // TreeSet compares strings by the Unicode value of each character, not by the Vietnamese alphabet: "Đức" comes after "Vy".
        System.out.println("TreeSet has Đức: " + new TreeSet<>(List.of("Vy", "Đức", "Bảo", "Dung")));
    }
}
