package vn.moc.orders;

// One item on the menu (field names follow backend/DOMAIN.md). The price is in dong.
// abstract: you cannot create "a generic item", only Drink, IcedDrink, Pastry.
public abstract class MenuItem implements Sellable {
    private final long id;
    private final String name;
    private final long price;

    protected MenuItem(long id, String name, long price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0: " + price);
        }
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPrice() {
        return price;
    }

    @Override
    public String code() {
        return "MON-" + id;
    }

    // final: a subclass cannot rewrite the "base price + surcharge" formula, it only decides the surcharge.
    @Override
    public final long unitPrice() {
        return price + surcharge();
    }

    // Every kind of item MUST state its own surcharge (it may be 0). Forgetting it is a compile error.
    protected abstract long surcharge();

    @Override
    public String description() {
        return name;
    }
}
