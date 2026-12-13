package vn.moc.orderapi;

// A checked exception (extends Exception, not RuntimeException): the payment gateway refuses or does not respond.
public class PaymentException extends Exception {

    public PaymentException(String message) {
        super(message);
    }
}
