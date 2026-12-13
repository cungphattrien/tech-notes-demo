package vn.moc.orders;

// An iced drink is a drink (extends Drink): served in a plastic cup, which adds 3,000 dong.
public class IcedDrink extends Drink {
    static final long PLASTIC_CUP_FEE = 3_000;

    public IcedDrink(long id, String name, long price, boolean largeCup) {
        super(id, name, price, largeCup);
    }

    @Override
    public long unitPrice() {
        return super.unitPrice() + PLASTIC_CUP_FEE;   // the Drink price (cup size included) plus the plastic cup fee
    }

    @Override
    public String description() {
        return super.description() + ", iced";
    }
}
