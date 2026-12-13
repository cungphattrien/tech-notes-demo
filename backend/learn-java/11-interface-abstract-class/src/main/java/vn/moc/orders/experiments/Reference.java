package vn.moc.orders.experiments;

import vn.moc.orders.Drink;
import vn.moc.orders.MenuItem;
import vn.moc.orders.Order;

// A class-typed variable holds a reference to the object, not the object itself.
public class Reference {

    public static void main(String[] args) {
        MenuItem milkCoffee = new Drink(1, "Cà phê sữa", 35_000, false);

        Order maiOrder = new Order("Mai");
        Order otherRef = maiOrder;                 // does not create a new object, only copies the reference
        otherRef.addItem(milkCoffee, 2);
        System.out.println("maiOrder.totalAmount() = " + maiOrder.totalAmount());

        Order newOrder = new Order("Mai");            // a second object, same customer name
        System.out.println("maiOrder == otherRef : " + (maiOrder == otherRef));
        System.out.println("maiOrder == newOrder   : " + (maiOrder == newOrder));

        System.out.println("Printing the object directly: " + maiOrder);
    }
}
