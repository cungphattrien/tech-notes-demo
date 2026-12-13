package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Count popular combos: the key is the list of items of one order. That list can still be modified after it became a key.
public class TryMutatedKey {

    public static void main(String[] args) {
        Map<List<String>, Integer> countsByCombo = new HashMap<>();

        List<String> lanOrder = new ArrayList<>(List.of("Trà đào", "Bánh mì que"));
        countsByCombo.merge(lanOrder, 1, Integer::sum);
        System.out.println("After Lan's order: " + countsByCombo);

        // Lan orders one more milk coffee; the code adds the item to EXACTLY the list that is serving as a key in the map.
        lanOrder.add("Cà phê sữa");
        List<String> threeItemCombo = List.of("Trà đào", "Bánh mì que", "Cà phê sữa");
        System.out.println("Map prints: " + countsByCombo);
        System.out.println("get(threeItemCombo) = " + countsByCombo.get(threeItemCombo)
                + ", containsKey(lanOrder) = " + countsByCombo.containsKey(lanOrder));

        // Hùng orders exactly the three-item combo: the map does not find the old key so it adds another "duplicate" key.
        countsByCombo.merge(threeItemCombo, 1, Integer::sum);
        System.out.println("After Hùng's order: " + countsByCombo + ", size = " + countsByCombo.size());
    }
}
