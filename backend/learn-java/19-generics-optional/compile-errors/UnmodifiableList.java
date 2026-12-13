import java.util.List;
import vn.moc.orders.Sellable;
import vn.moc.orders.Drink;
import vn.moc.orders.Voucher;

// Compile by hand to see the error: javac -cp ../target/classes -d /tmp UnmodifiableList.java
public class UnmodifiableList {

    static long totalAmount(List<Sellable> sellable) {
        long total = 0;
        for (Sellable h : sellable) {
            total += h.unitPrice();
        }
        return total;
    }

    public static void main(String[] args) {
        List<Drink> drink = List.of(new Drink(1, "Cà phê sữa", 35_000));
        System.out.println(totalAmount(drink));

        List<? extends Sellable> readOnly = drink;
        readOnly.add(new Voucher(100_000));
    }
}
