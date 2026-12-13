package vn.moc.orders.experiments;

import java.util.HashMap;

// You know there will be about 1,000 keys: are new HashMap<>(1000) and HashMap.newHashMap(1000) the same?
// Run: java --add-opens java.base/java.util=ALL-UNNAMED ... vn.moc.orders.experiments.TryInitialCapacity
public class TryInitialCapacity {

    static void count(String name, HashMap<Long, String> map) {
        int lanLarge = 0;
        int before = -1;
        for (long code = 1; code <= 1_000; code++) {
            map.put(code, "order " + code);
            int after = InsideHashMap.bucketCount(map);
            if (before != -1 && after != before) {
                lanLarge++;
                System.out.printf("  %s: element %d made the array grow from %d to %d buckets%n", name, code, before, after);
            }
            before = after;
        }
        System.out.printf("%s: %d growths after the first element, finally %d buckets%n", name, lanLarge, before);
    }

    public static void main(String[] args) {
        count("new HashMap<>()", new HashMap<>());
        count("new HashMap<>(1000)", new HashMap<>(1000));
        count("HashMap.newHashMap(1000)", HashMap.newHashMap(1000));
    }
}
