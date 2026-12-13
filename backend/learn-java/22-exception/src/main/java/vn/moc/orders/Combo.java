package vn.moc.orders;

import java.util.ArrayList;
import java.util.List;

// A combo is made of several sellable things sold at one price. A combo is not "an" item: it "has" items.
public class Combo implements Sellable {
    private final String code;
    private final String name;
    private final long comboPrice;
    private final List<Sellable> parts;

    public Combo(String code, String name, long comboPrice, Sellable... parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException("A combo needs at least 2 parts");
        }
        this.code = code;
        this.name = name;
        this.comboPrice = comboPrice;
        this.parts = List.of(parts);
        if (comboPrice >= retailPrice()) {
            throw new IllegalArgumentException("Combo price " + comboPrice + " must be cheaper than buying separately " + retailPrice());
        }
    }

    // The price when buying each part separately: ask the parts themselves (delegation), do not recalculate.
    public long retailPrice() {
        long total = 0;
        for (Sellable part : parts) {
            total += part.unitPrice();
        }
        return total;
    }

    @Override
    public String code() {
        return "COMBO-" + code;
    }

    @Override
    public String description() {
        List<String> name = new ArrayList<>();
        for (Sellable part : parts) {
            name.add(part.description());
        }
        return this.name + ": " + String.join(" + ", name);
    }

    @Override
    public long unitPrice() {
        return comboPrice;
    }

    // A combo is already a special price, so no extra 10% discount.
    @Override
    public boolean discountable() {
        return false;
    }
}
