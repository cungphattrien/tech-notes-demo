package vn.moc.orders;

// A pastry has no surcharge, but it still has to say so because surcharge() is abstract.
public class Pastry extends MenuItem implements NeedsPreparation {

    public Pastry(long id, String name, long price) {
        super(id, name, price);
    }

    @Override
    protected long surcharge() {
        return 0;
    }

    // A pastry only needs to be warmed up.
    @Override
    public int prepMinutes() {
        return 1;
    }
}
