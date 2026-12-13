package vn.moc.orders.experiments;

// The first approach: one class for every item, told apart by a "kind" string and an if chain. See TryItemsByKind.
public class ItemsByKind {
    private final String name;
    private final long price;
    private final String kind;     // "pastry", "drink", "iced-drink"
    private final boolean largeCup;   // only meaningful for drinks

    public ItemsByKind(String name, long price, String kind, boolean largeCup) {
        this.name = name;
        this.price = price;
        this.kind = kind;
        this.largeCup = largeCup;
    }

    public long unitPrice() {
        long result = price;
        if (kind.equals("drink") || kind.equals("iced-drink")) {
            if (largeCup) {
                result += 10_000;
            }
        }
        if (kind.equals("iced-drink")) {
            result += 3_000;
        }
        return result;
    }

    public String description() {
        return name + " [" + kind + "]";
    }
}
