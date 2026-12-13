import vn.moc.orders.OrderStatus;

// Compile by hand to see the error: javac -cp ../target/classes -d ../target/errors MissingStatus.java
public class MissingStatus {

    static String labelSample(OrderStatus s) {
        return switch (s) {
            case NEW -> "gray";
            case PAID -> "blue";
            case DONE -> "green";
        };
    }
}
