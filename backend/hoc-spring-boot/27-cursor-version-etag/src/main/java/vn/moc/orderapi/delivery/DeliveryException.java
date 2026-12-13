package vn.moc.orderapi.delivery;

// The delivery service returns a 5xx error (maintenance, overload): a temporary error, a retry may succeed.
public class DeliveryException extends RuntimeException {

    public DeliveryException(String message) {
        super(message);
    }
}
