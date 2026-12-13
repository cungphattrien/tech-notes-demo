package vn.moc.orders;

// A drink is an item (extends MenuItem) with an extra cup size. A large cup has a 10,000 dong surcharge.
public class Drink extends MenuItem {
    static final long LARGE_CUP_SURCHARGE = 10_000;

    private final boolean largeCup;

    public Drink(long id, String name, long price, boolean largeCup) {
        super(id, name, price);
        this.largeCup = largeCup;
    }

    public boolean isLargeCup() {
        return largeCup;
    }

    @Override
    protected long surcharge() {
        if (largeCup) {
            return LARGE_CUP_SURCHARGE;
        }
        return 0;
    }

    @Override
    public String description() {
        if (largeCup) {
            return super.description() + " (large cup)";
        }
        return super.description();
    }
}
