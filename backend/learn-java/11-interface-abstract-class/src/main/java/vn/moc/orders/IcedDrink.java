package vn.moc.orders;

// An iced drink is a drink (extends Drink): it adds 3,000 dong plastic cup fee to the Drink surcharge.
public class IcedDrink extends Drink {
    static final long PLASTIC_CUP_FEE = 3_000;

    public IcedDrink(long id, String name, long price, boolean largeCup) {
        super(id, name, price, largeCup);
    }

    @Override
    protected long surcharge() {
        return super.surcharge() + PLASTIC_CUP_FEE;
    }

    @Override
    public String description() {
        return super.description() + ", iced";
    }
}
