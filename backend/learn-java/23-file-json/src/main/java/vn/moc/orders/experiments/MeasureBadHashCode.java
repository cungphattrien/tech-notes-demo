package vn.moc.orders.experiments;

import java.util.HashMap;
import java.util.Map;
import java.util.function.LongFunction;

// One key, the "order code", with three ways to write hashCode. Put N keys, then get all N back and measure the time.
// Run: java --add-opens java.base/java.util=ALL-UNNAMED ... vn.moc.orders.experiments.MeasureBadHashCode
public class MeasureBadHashCode {

    // Good: a record generates hashCode from the code field, so different codes spread evenly across buckets.
    record GoodKey(long code) {
    }

    // Bad: every key has the same hashCode 42, so they all land in one bucket. Not Comparable.
    static final class BadKey {
        final long code;

        BadKey(long code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof BadKey name && name.code == code;
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    // Still bad as above, but Comparable: HashMap uses compareTo to arrange the keys in the bucket's tree.
    static final class BadKeyComparable implements Comparable<BadKeyComparable> {
        final long code;

        BadKeyComparable(long code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof BadKeyComparable name && name.code == code;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public int compareTo(BadKeyComparable other) {
            return Long.compare(code, other.code);
        }
    }

    static <K> long measureMs(int n, LongFunction<K> makeKey, String name) {
        HashMap<K, Long> map = new HashMap<>();
        long start = System.nanoTime();
        for (long i = 0; i < n; i++) {
            map.put(makeKey.apply(i), i);
        }
        long total = 0;
        for (long i = 0; i < n; i++) {
            total += map.get(makeKey.apply(i));
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        // The key with code 0: GoodKey has hashCode 0 so it is in bucket 0; the two bad kinds have hashCode 42 so they are in bucket 42.
        int bucketOfKey0 = name.equals("GoodKey") ? 0 : 42 & (InsideHashMap.bucketCount(map) - 1);
        System.out.printf("%-15s N = %,6d: %,6d ms, %,6d buckets, the bucket holding key 0 is %s%n",
                name, n, ms, InsideHashMap.bucketCount(map), InsideHashMap.nodeKind(map, bucketOfKey0));
        return total;
    }

    public static void main(String[] args) {
        for (int i = 0; i < 3; i++) {             // run once for the JIT, no printing
            runQuietly(GoodKey::new);
            runQuietly(BadKey::new);
            runQuietly(BadKeyComparable::new);
        }
        for (int n : new int[] {5_000, 20_000}) {
            measureMs(n, GoodKey::new, "GoodKey");
            measureMs(n, BadKey::new, "BadKey");
            measureMs(n, BadKeyComparable::new, "BadKeyComparable");
        }
    }

    static <K> void runQuietly(LongFunction<K> makeKey) {
        Map<K, Long> map = new HashMap<>();
        for (long i = 0; i < 2_000; i++) {
            map.put(makeKey.apply(i), i);
            map.get(makeKey.apply(i));
        }
    }
}
