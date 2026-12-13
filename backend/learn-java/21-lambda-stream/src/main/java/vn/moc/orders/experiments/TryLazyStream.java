package vn.moc.orders.experiments;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// A "lazy" Stream: the intermediate steps (filter, map) only run when there is a terminal step (toList, findFirst...).
// Each element goes through the whole pipeline before the next one, and findFirst stops as soon as it sees a result.
public class TryLazyStream {

    public static void main(String[] args) {
        List<Long> orderAmounts = List.of(35_000L, 90_000L, 121_500L, 15_000L, 158_000L);

        System.out.println("1. Only filter and map, no terminal step:");
        Stream<Long> notRun = orderAmounts.stream()
                .filter(t -> {
                    System.out.println("   filter " + t);
                    return t >= 100_000;
                })
                .map(t -> t / 1_000);
        System.out.println("   (no filter line has been printed)");

        System.out.println("2. Add findFirst:");
        Optional<Long> firstBigOrder = notRun.findFirst();
        System.out.println("   result: " + firstBigOrder.orElseThrow() + " thousand");

        System.out.println("3. toList: go through the whole list, each element passes filter and then map:");
        List<Long> all = orderAmounts.stream()
                .filter(t -> {
                    System.out.println("   filter " + t);
                    return t >= 100_000;
                })
                .map(t -> {
                    System.out.println("   map    " + t);
                    return t / 1_000;
                })
                .toList();
        System.out.println("   result: " + all);
    }
}
