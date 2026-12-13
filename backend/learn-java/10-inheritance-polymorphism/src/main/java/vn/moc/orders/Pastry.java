package vn.moc.orders;

// A pastry has nothing special about price: it does not override unitPrice() or description() and uses MenuItem's as they are.
public class Pastry extends MenuItem {

    public Pastry(long id, String name, long price) {
        super(id, name, price);
    }
}
