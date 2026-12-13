package vn.moc.orders;

import java.util.ArrayList;
import java.util.List;

// A drink is an item (extends MenuItem: the "is a" relationship),
// and HAS a list of options (composition: the "has a" relationship). No more subclass for every combination.
public class Drink extends MenuItem {

    private final List<Option> options;

    public Drink(long id, String name, long price, Option... options) {
        super(id, name, price);
        List<Option> list = List.of(options);
        if (list.contains(Option.HOT) && list.contains(Option.ICE)) {
            throw new IllegalArgumentException("A drink cannot be both hot and iced");
        }
        this.options = list;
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
}
