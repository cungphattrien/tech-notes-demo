package vn.moc.orders.experiments;

import java.util.List;
import vn.moc.orders.Pastry;
import vn.moc.orders.Drink;
import vn.moc.orders.MenuItem;
import vn.moc.orders.Option;

// The price list of the previous post, redone with one Drink class and options: the prices must be identical.
public class TryPolymorphism {

    public static void main(String[] args) {
        List<MenuItem> menu = List.of(
                new Pastry(4, "Bánh mì que", 15_000),
                new Drink(1, "Cà phê sữa", 35_000),
                new Drink(1, "Cà phê sữa", 35_000, Option.LARGE_CUP),
                new Drink(3, "Trà đào", 45_000, Option.ICE),
                new Drink(3, "Trà đào", 45_000, Option.LARGE_CUP, Option.ICE),
                new Drink(3, "Trà đào", 45_000, Option.TAPIOCA),
                new Drink(3, "Trà đào", 45_000, Option.ICE, Option.TAPIOCA));

        for (MenuItem item : menu) {
            System.out.printf("%-6s %-34s %,7d%n", item.getClass().getSimpleName(), item.description(), item.unitPrice());
        }
    }
}
