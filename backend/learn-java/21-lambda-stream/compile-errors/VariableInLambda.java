import java.util.List;
import vn.moc.orders.Order;

// Compile by hand to see the error: javac -cp ../target/classes -d ../target/errors VariableInLambda.java
public class VariableInLambda {

    public static void main(String[] args) {
        List<Order> orders = List.of(new Order("Lan"), new Order("Mai"));
        long total = 0;
        orders.forEach(order -> total += order.payable());
        System.out.println(total);
    }
}
