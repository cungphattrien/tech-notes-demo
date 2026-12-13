package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.List;
import vn.moc.orders.Pastry;
import vn.moc.orders.Sellable;
import vn.moc.orders.Drink;
import vn.moc.orders.MenuItem;

// ? extends and ? super: write one method that accepts List<Drink>, List<Pastry>... instead of only List<Sellable>.
public class TryWildcard {

    // Reading from a list: every element is at least Sellable, so unitPrice() can be called. Nothing can be added.
    static long totalAmount(List<? extends Sellable> sellable) {
        long total = 0;
        for (Sellable h : sellable) {
            total += h.unitPrice();
        }
        return total;
    }

    // Writing to a list: any list that can hold a Drink (List<Drink>, List<MenuItem>, List<Object>...) is accepted.
    static void addPeachTea(List<? super Drink> list) {
        list.add(new Drink(3, "Trà đào", 45_000));
    }

    public static void main(String[] args) {
        List<Drink> drink = List.of(new Drink(1, "Cà phê sữa", 35_000), new Drink(2, "Bạc xỉu", 39_000));
        List<Pastry> pastry = List.of(new Pastry(4, "Bánh mì que", 15_000));
        System.out.println("Total drinks: " + totalAmount(drink) + ", total pastries: " + totalAmount(pastry));

        List<MenuItem> todayItem = new ArrayList<>(pastry);
        addPeachTea(todayItem);
        System.out.println("Items today: " + todayItem.size() + " items, total " + totalAmount(todayItem));

        // Type erasure: at runtime the type parameters are gone, so these two lists are the same class.
        List<String> text = new ArrayList<>();
        List<Long> book = new ArrayList<>();
        System.out.println("ArrayList<String> and ArrayList<Long> are the same class at runtime: " + (text.getClass() == book.getClass()));
    }
}
