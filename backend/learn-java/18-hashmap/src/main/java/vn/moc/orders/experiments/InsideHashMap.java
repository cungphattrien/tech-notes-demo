package vn.moc.orders.experiments;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

// FOR LEARNING ONLY: read the private field of java.util.HashMap with reflection to see the inner bucket array.
// Needs to run with --add-opens java.base/java.util=ALL-UNNAMED. Never do this in real code:
// the inner field name may change in a later JDK.
final class InsideHashMap {

    private InsideHashMap() {
    }

    // The current number of buckets (the length of the table array). 0 if the map has never had a put (the array is created lazily).
    static int bucketCount(HashMap<?, ?> map) {
        Object[] table = table(map);
        return table == null ? 0 : table.length;
    }

    // For every bucket that has elements: "position: key1 -> key2 ..." (following the next pointer of each node).
    static List<String> buckets(HashMap<?, ?> map) {
        Object[] table = table(map);
        List<String> result = new ArrayList<>();
        if (table == null) {
            return result;
        }
        for (int i = 0; i < table.length; i++) {
            StringBuilder sb = new StringBuilder();
            for (Object node = table[i]; node != null; node = doc(node, "next")) {
                sb.append(sb.isEmpty() ? "" : " -> ").append(doc(node, "key"));
            }
            if (!sb.isEmpty()) {
                result.add(String.format("bucket %2d: %s", i, sb));
            }
        }
        return result;
    }

    // The node type in a bucket: "Node" (linked list) or "TreeNode" (red-black tree).
    static String nodeKind(HashMap<?, ?> map, int bucket) {
        Object node = table(map)[bucket];
        return node == null ? "empty" : node.getClass().getSimpleName();
    }

    private static Object[] table(HashMap<?, ?> map) {
        return (Object[]) doc(map, "table");
    }

    private static Object doc(Object o, String name) {
        try {
            Class<?> c = o.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(o);
                } catch (NoSuchFieldException e) {
                    c = c.getSuperclass();
                }
            }
            throw new IllegalStateException("No such field " + name);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
