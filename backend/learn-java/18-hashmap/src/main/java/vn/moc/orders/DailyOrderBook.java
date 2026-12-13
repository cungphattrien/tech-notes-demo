package vn.moc.orders;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// The shop's order book for the day: receive orders and issue codes, look up by code, the preparation queue, end-of-day statistics.
// Each job uses a kind of collection chosen by how it is used (see the Collections post).
public class DailyOrderBook {

    // Map: look up by code. LinkedHashMap instead of HashMap to iterate in the order the orders were received.
    private final Map<Long, Order> byCode = new LinkedHashMap<>();
    // A Deque used as a queue: the order received first is prepared first (add at the end, take from the front).
    private final Deque<Long> waitingForPrep = new ArrayDeque<>();
    private long nextCode = 1;

    // Issue a new code (an old code is never reused, even when an order is cancelled), then put it in the queue.
    public long receive(Order order) {
        long code = nextCode++;
        byCode.put(code, order);
        waitingForPrep.addLast(code);
        return code;
    }

    // Returns null if there is no order with this code.
    public Order find(long code) {
        return byCode.get(code);
    }

    public boolean cancel(long code) {
        waitingForPrep.remove(code);
        return byCode.remove(code) != null;
    }

    // The next order code to prepare; null when the queue is empty.
    public Long nextToPrepare() {
        return waitingForPrep.pollFirst();
    }

    public int ordersWaitingForPrep() {
        return waitingForPrep.size();
    }

    public int orderCount() {
        return byCode.size();
    }

    // Every order of one customer, in the order placed. "lan" and "Lan" are the same customer (NameNormalizer.compareKey).
    public List<Order> orderOf(String guestName) {
        String key = NameNormalizer.compareKey(guestName);
        List<Order> result = new ArrayList<>();
        for (Order order : byCode.values()) {
            if (NameNormalizer.compareKey(order.getCustomerName()).equals(key)) {
                result.add(order);
            }
        }
        return result;
    }

    // Customers who came during the day, once each, in the order they first came.
    // The Map key is the compare key, the value is the name as the customer typed it on the first order.
    public Set<String> customersOfDay() {
        Map<String, String> byKey = new LinkedHashMap<>();
        for (Order order : byCode.values()) {
            byKey.putIfAbsent(NameNormalizer.compareKey(order.getCustomerName()), order.getCustomerName());
        }
        return new LinkedHashSet<>(byKey.values());
    }

    // The total quantity sold per item (by the description on the receipt), in the order items first appeared.
    public Map<String, Integer> quantityByItem() {
        Map<String, Integer> count = new LinkedHashMap<>();
        for (Order order : byCode.values()) {
            for (OrderLine line : order.getLines()) {
                count.merge(line.getItemName(), line.getQuantity(), Integer::sum);
            }
        }
        return count;
    }

    // How many orders each combo (the set of items in one order, regardless of the order they were ordered) appears in.
    // The key is Set.copyOf(...): immutable, so nobody can change the key after it is in the map (see the HashMap post).
    // A Set, not a List: "peach tea, pastry" and "pastry, peach tea" are the same combo.
    public Map<Set<String>, Integer> countByCombo() {
        Map<Set<String>, Integer> count = new HashMap<>();
        for (Order order : byCode.values()) {
            Set<String> item = new HashSet<>();
            for (OrderLine line : order.getLines()) {
                item.add(line.getItemName());
            }
            if (!item.isEmpty()) {
                count.merge(Set.copyOf(item), 1, Integer::sum);
            }
        }
        return count;
    }

    // The n best-selling items. A Map cannot be sorted by value, so copy the (item, quantity) pairs into a List and sort that.
    public List<Map.Entry<String, Integer>> bestSeller(int n) {
        List<Map.Entry<String, Integer>> pair = new ArrayList<>(quantityByItem().entrySet());
        pair.sort(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()));
        return pair.subList(0, Math.min(n, pair.size()));
    }

    // At the end of the day remove empty orders (the customer opened an order and ordered nothing). Returns the number of orders removed.
    // removeIf instead of a for-each loop with remove inside (that loop throws ConcurrentModificationException).
    public int removeEmptyOrders() {
        int before = byCode.size();
        byCode.values().removeIf(order -> order.getLines().isEmpty());
        waitingForPrep.removeIf(code -> !byCode.containsKey(code));
        return before - byCode.size();
    }
}
