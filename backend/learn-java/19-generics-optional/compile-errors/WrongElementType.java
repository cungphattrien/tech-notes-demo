import java.util.ArrayList;
import java.util.List;
import vn.moc.orders.Order;

// Compile by hand to see the error: javac -cp ../target/classes -d /tmp WrongElementType.java
public class WrongElementType {
    public static void main(String[] args) {
        List<Order> orders = new ArrayList<>();
        orders.add(new Order("Lan"));
        orders.add("Mai");
    }
}
