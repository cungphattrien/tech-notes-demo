package vn.moc.orderapi;

// The payment gateway that prepaid orders go through. Libraries of real gateways usually report errors with a checked exception
// (like IOException), so this interface does too: the caller is forced to handle PaymentException.
public interface PaymentGateway {

    void refund(long orderId, long amount) throws PaymentException;
}
