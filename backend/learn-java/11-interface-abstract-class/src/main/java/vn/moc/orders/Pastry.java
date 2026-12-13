package vn.moc.orders;

// A pastry has no surcharge, but it still has to say so because surcharge() is abstract.
public class Pastry extends MenuItem {

    public Pastry(long id, String name, long price) {
        super(id, name, price);
    }

    @Override
    protected long surcharge() {
        return 0;
    }
}
