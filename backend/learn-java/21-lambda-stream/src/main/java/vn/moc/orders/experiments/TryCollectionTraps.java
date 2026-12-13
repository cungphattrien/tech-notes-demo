package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Two common traps: a list that cannot be modified, and remove(int) versus remove(Object) on a List<Long>.
public class TryCollectionTraps {

    public static void main(String[] args) {
        // 1. List.of and Arrays.asList return lists you cannot add elements to.
        List<String> fixedItem = List.of("ca-phe-sua", "tra-dao");
        try {
            fixedItem.add("bac-xiu");
        } catch (UnsupportedOperationException e) {
            System.out.println("List.of(...).add: " + e);
        }
        List<String> fromArray = Arrays.asList("ca-phe-sua", "tra-dao");
        fromArray.set(0, "bac-xiu");                          // changing in place is fine
        try {
            fromArray.add("banh-mi-que");                     // changing the size is not
        } catch (UnsupportedOperationException e) {
            System.out.println("Arrays.asList(...).add: " + e + ", sau set: " + fromArray);
        }
        List<String> editable = new ArrayList<>(fixedItem); // to modify it, copy into an ArrayList
        editable.add("bac-xiu");
        System.out.println("new ArrayList<>(List.of(...)).add: " + editable);

        // 2. The preparation queue is a list of order codes. The bar finishes order code 2 and wants to remove it from the queue.
        List<Long> waitingForPrep2 = new ArrayList<>(List.of(5L, 2L, 7L, 9L));
        waitingForPrep2.remove(2);                                  // 2 is an int: removes the element at POSITION 2 (code 7)
        System.out.println("remove(2):  " + waitingForPrep2);
        waitingForPrep2 = new ArrayList<>(List.of(5L, 2L, 7L, 9L));
        waitingForPrep2.remove(Long.valueOf(2));                    // removes the element WITH VALUE 2
        System.out.println("remove(Long.valueOf(2)): " + waitingForPrep2);
    }
}
