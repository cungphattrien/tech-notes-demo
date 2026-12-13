package vn.moc.orders;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// A drink is an item (extends MenuItem: the "is a" relationship),
// and HAS a list of options (composition: the "has a" relationship). No more subclass for every combination.
public class Drink extends MenuItem implements NeedsPreparation {

    private final List<Option> options;

    public Drink(long id, String name, long price, Option... options) {
        super(id, name, price);
        List<Option> list = List.of(options);
        if (list.contains(Option.HOT) && list.contains(Option.ICE)) {
            throw new IllegalArgumentException("A drink cannot be both hot and iced");
        }
        this.options = list;
    }

    // 3 minutes for a basic cup, plus 1 minute for each option (extra ice, extra topping...).
    @Override
    public int prepMinutes() {
        return 3 + options.size();
    }

    public List<Option> getOptions() {
        return options;   // List.of is already a read-only list
    }

    // Surcharge = the sum of the surcharges of each option. The drink does not need to know whether it is a large cup or tapioca.
    @Override
    protected long surcharge() {
        long total = 0;
        for (Option t : options) {
            total += t.surcharge();
        }
        return total;
    }

    @Override
    public String description() {
        if (options.isEmpty()) {
            return super.description();
        }
        List<String> name = new ArrayList<>();
        for (Option t : options) {
            name.add(t.name());
        }
        return super.description() + " (" + String.join(", ", name) + ")";
    }

    // Two drinks are equal when the MenuItem part is equal AND the options are the same, regardless of the order they were chosen:
    // "ice, tapioca" and "tapioca, ice" are the same cup. That is why we compare as a Set, not a List.
    @Override
    public boolean equals(Object o) {
        return super.equals(o) && Set.copyOf(options).equals(Set.copyOf(((Drink) o).options));
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Set.copyOf(options).hashCode();
    }

    @Override
    public String toString() {
        return "Drink[id=" + getId() + ", name=" + getName() + ", price=" + getPrice() + ", options=" + options + "]";
    }
}
