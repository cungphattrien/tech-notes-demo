package vn.moc.orders;

// One item on the menu (field names follow backend/DOMAIN.md). The price is in dong.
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
}
