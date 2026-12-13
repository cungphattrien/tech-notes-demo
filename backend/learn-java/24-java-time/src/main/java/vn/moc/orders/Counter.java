package vn.moc.orders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// A counter shared by every kind of key: item (String), combo (Set<String>), order status...
// K is a type parameter: the user picks K when creating one, for example new Counter<String>(), and the compiler
// checks that every call to add(...) has the right type K.
public class Counter<K> {

    // Keeps the keys in the order they first appeared, like the statistics in the Collections post.
    private final Map<K, Integer> count = new LinkedHashMap<>();

    public void add(K key, int quantity) {
        count.merge(key, quantity, Integer::sum);
    }

    public void add(K key) {
        add(key, 1);
    }

    // 0 if this key has never been counted.
    public int countOf(K key) {
        return count.getOrDefault(key, 0);
    }

    // A read-only view: the outside can look at it but cannot change the counts.
    public Map<K, Integer> all() {
        return Collections.unmodifiableMap(count);
    }

    // The n most counted keys; ties keep the order they first appeared (List.sort is stable).
    public List<Map.Entry<K, Integer>> most(int n) {
        List<Map.Entry<K, Integer>> pair = new ArrayList<>(count.entrySet());
        pair.sort(Map.Entry.<K, Integer>comparingByValue(Comparator.reverseOrder()));
        return List.copyOf(pair.subList(0, Math.min(n, pair.size())));
    }
}
