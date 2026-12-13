package vn.moc.orders;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

// Factory: the ONLY place that knows each item's id, name, price and which class it is (Drink or Pastry).
// The outside only says the item code and options; changing the price of peach tea means editing one line here.
public class Menu {

    // The raw data of one menu item. private: the outside does not need to know how it is stored.
    private record MenuEntry(long id, String name, long price, boolean isDrink) {
    }

    private final Map<String, MenuEntry> byCode = new LinkedHashMap<>();

    private Menu() {
    }

    // Static factory method: the name says what is created, instead of a nameless constructor.
    public static Menu ofMocShop() {
        Menu menu = new Menu();
        menu.byCode.put("ca-phe-sua", new MenuEntry(1, "Cà phê sữa", 35_000, true));
        menu.byCode.put("bac-xiu", new MenuEntry(2, "Bạc xỉu", 39_000, true));
        menu.byCode.put("tra-dao", new MenuEntry(3, "Trà đào", 45_000, true));
        menu.byCode.put("banh-mi-que", new MenuEntry(4, "Bánh mì que", 15_000, false));
        menu.byCode.put("ca-phe-den", new MenuEntry(5, "Cà phê đen", 29_000, true));
        return menu;
    }

    // Factory method: the caller gets a MenuItem and does not need to know whether it is a Drink or a Pastry.
    public MenuItem pick(String code, Option... options) {
        MenuEntry m = byCode.get(code);
        if (m == null) {
            throw new IllegalArgumentException("No item with code " + code + ". Codes on sale: " + byCode.keySet());
        }
        if (m.isDrink()) {
            return new Drink(m.id(), m.name(), m.price(), options);
        }
        if (options.length > 0) {
            throw new IllegalArgumentException(m.name() + " has no options");
        }
        return new Pastry(m.id(), m.name(), m.price());
    }

    public Set<String> codes() {
        return Set.copyOf(byCode.keySet());
    }
}
