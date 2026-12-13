package vn.moc.orders.experiments;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import vn.moc.orders.Pastry;
import vn.moc.orders.Drink;
import vn.moc.orders.MenuItem;
import vn.moc.orders.Option;

// Best-seller statistics for the day: every time a customer orders, it is a NEW MenuItem object (as when reading from a receipt),
// and we count with HashMap<MenuItem, Integer>. This is only correct when MenuItem has a correct equals and hashCode.
public class TryStats {

    public static void main(String[] args) {
        List<MenuItem> sold = List.of(
                new Drink(3, "Trà đào", 45_000, Option.ICE, Option.TAPIOCA),
                new Drink(1, "Cà phê sữa", 35_000),
                new Drink(3, "Trà đào", 45_000, Option.ICE, Option.TAPIOCA),
                new Pastry(4, "Bánh mì que", 15_000),
                new Drink(1, "Cà phê sữa", 35_000),
                new Drink(3, "Trà đào", 45_000, Option.ICE, Option.TAPIOCA));

        Map<MenuItem, Integer> cups = new HashMap<>();
        for (MenuItem item : sold) {
            cups.merge(item, 1, Integer::sum);   // if absent, put 1; if present, add 1
        }
        System.out.println("Number of different items: " + cups.size());
        for (Map.Entry<MenuItem, Integer> line : cups.entrySet()) {
            System.out.println("  " + line.getValue() + " x " + line.getKey());
        }

        Set<MenuItem> maiFavouriteItem = new HashSet<>(Set.of(new Drink(1, "Cà phê sữa", 35_000)));
        System.out.println("Does Mai like milk coffee? " + maiFavouriteItem.contains(new Drink(1, "Cà phê sữa", 35_000)));

        MenuItem pastry = new Pastry(4, "Bánh mì que", 15_000);
        MenuItem drink = new Drink(4, "Bánh mì que", 15_000);   // same id, name and price but a different kind
        System.out.println("banh.equals(drink) = " + pastry.equals(drink) + ", drink.equals(banh) = " + drink.equals(pastry));
    }
}
