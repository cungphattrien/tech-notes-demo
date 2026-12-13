package vn.moc.orders;

// One item on the menu (field names follow backend/DOMAIN.md). The price is in dong.
// It is the parent class of Drink and Pastry.
public class MenuItem {
    private final long id;
    private final String name;
    private final long price;

    public MenuItem(long id, String name, long price) {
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

    // Selling price of one portion. A subclass overrides it if it has its own way to calculate.
    public long unitPrice() {
        return price;
    }

    // The display name on the receipt. A subclass overrides it to add details (cup size, ice...).
    public String description() {
        return name;
    }
}
