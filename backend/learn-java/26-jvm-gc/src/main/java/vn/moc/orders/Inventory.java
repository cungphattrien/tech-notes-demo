package vn.moc.orders;

import java.util.HashMap;
import java.util.Map;

// The remaining portions of items sold in limited quantity during the day (ready-made pastries, a seasonal cup of peach tea).
// Several threads (the cashier counter, the ordering page) call takeOne at the same time. "Check whether any are left, then subtract one" must be
// ONE step nobody can cut into: synchronized guarantees that at any moment only one thread is inside a method of this object.
public class Inventory {

    private final Map<String, Integer> remaining = new HashMap<>();

    public synchronized void imported(String itemCode, int partCount) {
        remaining.merge(itemCode, partCount, Integer::sum);
    }

    // true: took one portion; false: sold out (or the item is not limited).
    public synchronized boolean takeOne(String itemCode) {
        int child = remaining.getOrDefault(itemCode, 0);
        if (child <= 0) {
            return false;
        }
        remaining.put(itemCode, child - 1);
        return true;
    }

    public synchronized int child(String itemCode) {
        return remaining.getOrDefault(itemCode, 0);
    }
}
