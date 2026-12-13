package vn.moc.orders.experiments;

// Three ways to break a PublicOrder that the compiler does not stop.
public class TryPublicOrder {

    public static void main(String[] args) {
        PublicOrder order = new PublicOrder();
        order.guestName = "Mai";
        order.itemName.add("Trà đào");
        order.quantity.add(3);
        order.unitPrice.add(45_000L);
        order.itemName.add("Cà phê sữa");
        order.quantity.add(1);
        order.unitPrice.add(35_000L);
        System.out.println("Before            : " + order.totalAmount());

        // 1. Typing a negative quantity by mistake: nobody stops it.
        order.quantity.set(1, -1);
        System.out.println("Quantity -1       : " + order.totalAmount());
        order.quantity.set(1, 1);

        // 2. Removing an item from one list but forgetting the other two lists: the data goes out of sync.
        order.itemName.remove(0);
        System.out.println("After clearing name: " + order.itemName + " -> " + order.totalAmount());

        // 3. A new order: adding an item name but forgetting the quantity and unit price, so the program crashes when computing the total.
        PublicOrder newOrder = new PublicOrder();
        newOrder.itemName.add("Bánh mì que");
        System.out.println("Missing quantity  : " + newOrder.totalAmount());
    }
}
