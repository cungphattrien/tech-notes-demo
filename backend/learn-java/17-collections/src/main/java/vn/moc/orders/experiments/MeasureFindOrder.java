package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Look up an order by code: walk the whole List to find it, versus asking a HashMap directly.
// N orders in the book, 10,000 random code lookups. A List compares element by element, a Map jumps straight to the key.
public class MeasureFindOrder {

    // A shortened order: a code and a customer name. Enough to measure, no item lines needed.
    record OrderRef(long code, String customer) {
    }

    static OrderRef findInList(List<OrderRef> orders, long code) {
        for (OrderRef d : orders) {
            if (d.code() == code) {
                return d;
            }
        }
        return null;
    }

    public static void main(String[] args) {
        Random random = new Random(42);   // fixed seed: every run looks up the same codes
        for (int n : new int[] {1_000, 10_000, 100_000}) {
            List<OrderRef> list = new ArrayList<>();
            Map<Long, OrderRef> map = new HashMap<>();
            for (long code = 1; code <= n; code++) {
                OrderRef d = new OrderRef(code, "Customer " + code);
                list.add(d);
                map.put(code, d);
            }
            long[] haystack = new long[10_000];
            for (int i = 0; i < haystack.length; i++) {
                haystack[i] = 1 + random.nextInt(n);
            }

            for (long code : haystack) {         // run once so the JIT compiles before measuring
                findInList(list, code);
                map.get(code);
            }

            long start = System.nanoTime();
            int replaceInList = 0;
            for (long code : haystack) {
                if (findInList(list, code) != null) {
                    replaceInList++;
                }
            }
            long msList = (System.nanoTime() - start) / 1_000_000;

            start = System.nanoTime();
            int replaceInMap = 0;
            for (long code : haystack) {
                if (map.get(code) != null) {
                    replaceInMap++;
                }
            }
            long usMap = (System.nanoTime() - start) / 1_000;

            System.out.printf("N = %,d orders, 10,000 code lookups: List took %,d ms (found %,d), HashMap took %,d µs (found %,d)%n",
                    n, msList, replaceInList, usMap, replaceInMap);
        }
    }
}
