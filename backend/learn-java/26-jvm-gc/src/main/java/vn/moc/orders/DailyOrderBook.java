package vn.moc.orders;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LongSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

// The shop's order book for the day: receive orders and issue codes, look up by code, the preparation queue, end-of-day statistics.
// Safe when several threads share it (the cashier counter and the ordering page): every public method is synchronized,
// that is, they share ONE lock, which is the book object itself. "Issue a code, put it in the map, add to the queue" is one continuous step,
// so no thread sees the book in a half-done state (see the multithreading post).
// Each job uses a kind of collection chosen by how it is used (see the Collections post).
public class DailyOrderBook {

    // Map: look up by code. LinkedHashMap instead of HashMap to iterate in the order the orders were received.
    private final Map<Long, Order> byCode = new LinkedHashMap<>();
    // A Deque used as a queue: the order received first is prepared first (add at the end, take from the front).
    private final Deque<Long> waitingForPrep = new ArrayDeque<>();
    private long nextCode = 1;
    // The clock used to record the placed time. Tests pass a fixed clock; the real program uses the system clock.
    private final Clock clock;

    public DailyOrderBook() {
        this(Clock.systemUTC());
    }

    public DailyOrderBook(Clock clock) {
        this.clock = clock;
    }

    // Issue a new code (an old code is never reused, even when an order is cancelled), then put it in the queue.
    public synchronized long receive(Order order) {
        long code = nextCode++;
        order.recordPlacedAt(clock.instant());          // an order read back from a file that already has a time keeps it
        byCode.put(code, order);
        waitingForPrep.addLast(code);
        return code;
    }

    // Optional instead of null: the return type says plainly "there may be no order", and the caller must handle it.
    public synchronized Optional<Order> find(long code) {
        return Optional.ofNullable(byCode.get(code));
    }

    public synchronized boolean cancel(long code) {
        waitingForPrep.remove(code);
        return byCode.remove(code) != null;
    }

    // The next order code to prepare; empty when the queue is empty.
    public synchronized Optional<Long> nextToPrepare() {
        return Optional.ofNullable(waitingForPrep.pollFirst());
    }

    public synchronized int ordersWaitingForPrep() {
        return waitingForPrep.size();
    }

    public synchronized int orderCount() {
        return byCode.size();
    }

    // Every order of one customer, in the order placed. "lan" and "Lan" are the same customer (NameNormalizer.compareKey).
    // Stream: "take the orders, keep this customer's orders, collect into a List". The same result as the for loop in the Collections post.
    public synchronized List<Order> orderOf(String guestName) {
        String key = NameNormalizer.compareKey(guestName);
        return byCode.values().stream()
                .filter(order -> NameNormalizer.compareKey(order.getCustomerName()).equals(key))
                .toList();
    }

    // Customers who came during the day, once each, in the order they first came.
    // The Map key is the compare key, the value is the name as the customer typed it on the first order.
    // toMap with the merge function (a, b) -> a: two orders from the same customer keep the name on the first order.
    // Without a merge function, the second customer with the same key makes toMap throw IllegalStateException (see the Stream post).
    public synchronized Set<String> customersOfDay() {
        Map<String, String> byKey = byCode.values().stream()
                .collect(Collectors.toMap(
                        order -> NameNormalizer.compareKey(order.getCustomerName()),
                        Order::getCustomerName,
                        (first, after) -> first,
                        LinkedHashMap::new));
        return new LinkedHashSet<>(byKey.values());
    }

    // The total quantity sold per item (by the description on the receipt), in the order items first appeared.
    public synchronized Map<String, Integer> quantityByItem() {
        return countItems().all();
    }

    private Counter<String> countItems() {
        Counter<String> count = new Counter<>();
        for (Order order : byCode.values()) {
            for (OrderLine line : order.getLines()) {
                count.add(line.getItemName(), line.getQuantity());
            }
        }
        return count;
    }

    // How many orders each combo (the set of items in one order, regardless of the order they were ordered) appears in.
    // The key is Set.copyOf(...): immutable, so nobody can change the key after it is in the map (see the HashMap post).
    // A Set, not a List: "peach tea, pastry" and "pastry, peach tea" are the same combo.
    public synchronized Map<Set<String>, Integer> countByCombo() {
        Counter<Set<String>> count = new Counter<>();
        for (Order order : byCode.values()) {
            Set<String> item = new HashSet<>();
            for (OrderLine line : order.getLines()) {
                item.add(line.getItemName());
            }
            if (!item.isEmpty()) {
                count.add(Set.copyOf(item));
            }
        }
        return count.all();
    }

    // The n best-selling items (Counter does the sorting). Returns the BestSeller record instead of Map.Entry<String, Integer>:
    // reading item.name() and item.quantity() is clearer than getKey() and getValue().
    public synchronized List<BestSeller> bestSeller(int n) {
        return countItems().most(n).stream()
                .map(pair -> new BestSeller(pair.getKey(), pair.getValue()))
                .toList();
    }

    // The n combos that appear in the most orders.
    public synchronized List<BestSellerCombo> popularCombo(int n) {
        Counter<Set<String>> count = new Counter<>();
        countByCombo().forEach(count::add);
        return count.most(n).stream()
                .map(pair -> new BestSellerCombo(pair.getKey(), pair.getValue()))
                .toList();
    }

    // The number of orders in each status. EnumMap: a Map made for enum keys, iterates in declaration order
    // NEW, PAID, DONE, CANCELLED, and every status is present (even when it is 0).
    // groupingBy only creates groups for statuses that HAVE orders, so statuses with no orders must be added with 0 by hand.
    public synchronized Map<OrderStatus, Long> countByStatus() {
        Map<OrderStatus, Long> count = byCode.values().stream()
                .collect(Collectors.groupingBy(Order::getStatus,
                        () -> new EnumMap<>(OrderStatus.class),
                        Collectors.counting()));
        for (OrderStatus s : OrderStatus.values()) {
            count.putIfAbsent(s, 0L);
        }
        return count;
    }

    // Revenue for the day: the sum of the payable amounts of orders that have been paid (PAID, DONE).
    public synchronized long revenue() {
        return byCode.values().stream()
                .filter(order -> order.getStatus().paid())
                .mapToLong(Order::payable)
                .sum();
    }

    // Revenue for each day, with the day worked out in the zone time zone (for quán Mộc that is Asia/Ho_Chi_Minh).
    // The same Instant can be two different days in two time zones: 23:30 on the 13th in Vietnam is 16:30 on the 13th UTC,
    // while 00:30 on the 14th in Vietnam is 17:30 on the 13th UTC. TreeMap: the days in order.
    public synchronized Map<LocalDate, Long> revenueByDay(ZoneId zone) {
        return byCode.values().stream()
                .filter(order -> order.getStatus().paid() && order.getPlacedAt() != null)
                .collect(Collectors.groupingBy(order -> LocalDate.ofInstant(order.getPlacedAt(), zone),
                        TreeMap::new, Collectors.summingLong(Order::payable)));
    }

    // A new (unpaid) order that has waited longer than maxWait: the bar needs to call the customer back.
    // Compare two Instants without needing a time zone: "15 minutes" is 15 minutes everywhere.
    public synchronized List<Order> overdueOrder(Duration maxWait) {
        Instant moc = clock.instant().minus(maxWait);
        return byCode.values().stream()
                .filter(order -> order.getStatus() == OrderStatus.NEW && order.getPlacedAt() != null)
                .filter(order -> order.getPlacedAt().isBefore(moc))
                .toList();
    }

    // The count, minimum, maximum and average of the paid orders, in one pass.
    public synchronized LongSummaryStatistics paidOrderStats() {
        return byCode.values().stream()
                .filter(order -> order.getStatus().paid())
                .mapToLong(Order::payable)
                .summaryStatistics();
    }

    // The top-spending customer (by paid orders). Empty if no order has been paid yet.
    public synchronized Optional<CustomerSpend> topSpender() {
        return byCode.values().stream()
                .filter(order -> order.getStatus().paid())
                .collect(Collectors.groupingBy(order -> NameNormalizer.compareKey(order.getCustomerName()),
                        Collectors.summingLong(Order::payable)))
                .entrySet().stream()
                .map(pair -> new CustomerSpend(pair.getKey(), pair.getValue()))
                .max(Comparator.comparingLong(CustomerSpend::totalAmount));
    }

    // End-of-day closing: return every order in the book (to save to a file, to compute reports) and then REMOVE them from the book.
    // Without this step the book keeps every order since day one, and a program that runs long enough runs out of memory (the JVM post).
    // The order code keeps increasing and does not go back to 1, so a new day's codes never collide with the codes of days already saved.
    public synchronized List<Order> closeDay() {
        List<Order> allDay = List.copyOf(byCode.values());
        byCode.clear();
        waitingForPrep.clear();
        return allDay;
    }

    // At the end of the day remove empty orders (the customer opened an order and ordered nothing). Returns the number of orders removed.
    // removeIf instead of a for-each loop with remove inside (that loop throws ConcurrentModificationException).
    public synchronized int removeEmptyOrders() {
        int before = byCode.size();
        byCode.values().removeIf(order -> order.getLines().isEmpty());
        waitingForPrep.removeIf(code -> !byCode.containsKey(code));
        return before - byCode.size();
    }
}
