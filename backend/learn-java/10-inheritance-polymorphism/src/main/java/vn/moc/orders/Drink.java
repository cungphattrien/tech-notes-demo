package vn.moc.orders;

// A drink is an item (extends MenuItem) with an extra cup size. A large cup adds 10,000 dong.
public class Drink extends MenuItem {
    static final long LARGE_CUP_SURCHARGE = 10_000;

    private final boolean largeCup;

    public Drink(long id, String name, long price, boolean largeCup) {
        super(id, name, price);   // let MenuItem validate and assign id, name and price
        this.largeCup = largeCup;
    }

    public boolean isLargeCup() {
        return largeCup;
    }

    @Override
    public long unitPrice() {
        if (largeCup) {
            return super.unitPrice() + LARGE_CUP_SURCHARGE;
        }
        return super.unitPrice();
    }

    @Override
    public String description() {
        if (largeCup) {
            return super.description() + " (large cup)";
        }
        return super.description();
    }
}
