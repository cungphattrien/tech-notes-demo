package vn.moc.orders.experiments;

import java.util.HashMap;
import java.util.Map;

// A HashMap of item code -> price, seen from inside: the key's hashCode, the bucket it lands in, and the array growing.
// Run: java --add-opens java.base/java.util=ALL-UNNAMED ... vn.moc.orders.experiments.TryInsideHashMap
public class TryInsideHashMap {

    // Exactly the formula of java.util.HashMap: mix the high 16 bits into the low 16 bits, then take the position with & (n - 1).
    static int bucketOf(Object key, int bucketCount) {
        int h = key.hashCode();
        int mixed = h ^ (h >>> 16);
        return mixed & (bucketCount - 1);
    }

    public static void main(String[] args) {
        HashMap<String, Long> price = new HashMap<>();
        System.out.println("Just created: " + InsideHashMap.bucketCount(price) + " bucket");

        Map<String, Long> menu = Map.of("ca-phe-sua", 35_000L, "bac-xiu", 39_000L, "tra-dao", 45_000L,
                "banh-mi-que", 15_000L, "ca-phe-den", 29_000L);
        for (String code : new String[] {"ca-phe-sua", "bac-xiu", "tra-dao", "banh-mi-que", "ca-phe-den"}) {
            price.put(code, menu.get(code));
            System.out.printf("put %-12s hashCode = %11d -> bucket %2d (calculated by hand)%n",
                    code, code.hashCode(), bucketOf(code, InsideHashMap.bucketCount(price)));
        }
        System.out.println("After 5 items: " + InsideHashMap.bucketCount(price) + " bucket");
        InsideHashMap.buckets(price).forEach(b -> System.out.println("  " + b));

        // Add fake codes "mon-6", "mon-7"... and print every time the bucket array grows.
        int before = InsideHashMap.bucketCount(price);
        for (int i = 6; i <= 100; i++) {
            price.put("mon-" + i, 10_000L);
            int after = InsideHashMap.bucketCount(price);
            if (after != before) {
                System.out.printf("Element %3d: %3d -> %3d buckets (old threshold %d = %d x 0.75)%n",
                        price.size(), before, after, before * 3 / 4, before);
                before = after;
            }
        }
        System.out.println("tra-dao after the array grew: bucket " + bucketOf("tra-dao", before)
                + ", the price is still " + price.get("tra-dao"));
    }
}
