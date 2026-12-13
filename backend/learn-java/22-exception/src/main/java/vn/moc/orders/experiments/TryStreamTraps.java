package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import vn.moc.orders.Order;

// Four common traps with Stream.
public class TryStreamTraps {

    public static void main(String[] args) {
        List<Order> orders = List.of(new Order("Lan"), new Order("Mai"), new Order("Lan"));

        // 1. A stream can be used only once.
        Stream<Order> s = orders.stream();
        System.out.println("Run 1: " + s.count() + " orders");
        try {
            s.count();
        } catch (IllegalStateException e) {
            System.out.println("Run 2: " + e.getMessage());
        }

        // 2. toMap with two elements that have the same key: Lan has two orders.
        try {
            Map<String, Order> byCustomer = orders.stream()
                    .collect(Collectors.toMap(Order::getCustomerName, order -> order));
            System.out.println(byCustomer);
        } catch (IllegalStateException e) {
            System.out.println("toMap: " + e.getMessage().replaceAll("@[0-9a-f]+", "@..."));
        }

        // 3. toList() returns an unmodifiable list (Java 16+); Collectors.toList() returns a modifiable one.
        List<String> name = orders.stream().map(Order::getCustomerName).toList();
        try {
            name.add("Hùng");
        } catch (UnsupportedOperationException e) {
            System.out.println("toList().add: UnsupportedOperationException");
        }
        List<String> editableName = orders.stream().map(Order::getCustomerName).collect(Collectors.toList());
        editableName.add("Hùng");
        System.out.println("Collectors.toList().add: " + editableName);

        // 4. Parallel stream + forEach writing into a shared ArrayList: several threads write at once and elements get lost.
        for (int lan = 1; lan <= 3; lan++) {
            List<Long> result = new ArrayList<>();
            try {
                LongStream.rangeClosed(1, 100_000).parallel().forEach(result::add);
                System.out.println("parallel forEach run " + lan + ": " + result.size() + " elements (it should be 100000)");
            } catch (RuntimeException e) {
                System.out.println("parallel forEach run " + lan + ": " + e.getClass().getSimpleName());
            }
        }
        List<Long> correct = LongStream.rangeClosed(1, 100_000).parallel().boxed().toList();
        System.out.println("parallel toList: " + correct.size() + " elements");
    }
}
