package vn.moc.orders.experiments;

import java.util.List;
import vn.moc.orders.Pastry;
import vn.moc.orders.Drink;
import vn.moc.orders.IcedDrink;
import vn.moc.orders.MenuItem;

// The same MenuItem variable, the same unitPrice() call, but each object runs the method of its own class.
public class TryPolymorphism {

    public static void main(String[] args) {
        List<MenuItem> menu = List.of(
                new Pastry(4, "Bánh mì que", 15_000),
                new Drink(1, "Cà phê sữa", 35_000, false),
                new Drink(1, "Cà phê sữa", 35_000, true),
                new IcedDrink(3, "Trà đào", 45_000, false),
                new IcedDrink(3, "Trà đào", 45_000, true));

        for (MenuItem item : menu) {
            System.out.printf("%-9s %-28s %,7d%n", item.getClass().getSimpleName(), item.description(), item.unitPrice());
        }

        MenuItem item = new IcedDrink(3, "Trà đào", 45_000, true);
        System.out.println("mon instanceof Drink   : " + (item instanceof Drink));
        System.out.println("mon instanceof Banh     : " + (item instanceof Pastry));
        System.out.println("item.getPrice() (base price): " + item.getPrice());
    }
}
