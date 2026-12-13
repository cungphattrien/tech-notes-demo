package vn.moc.orderapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// A SIMULATED payment gateway: the demo calls no real gateway. Set moc.payment.simulate-error=true to make every refund fail,
// set moc.payment.delay-ms to make each refund wait longer (simulating a slow gateway).
@Component
public class FakePaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(FakePaymentGateway.class);

    private volatile boolean simulateError;
    private final long delayMs;

    public FakePaymentGateway(@Value("${moc.payment.simulate-error:false}") boolean simulateError,
                               @Value("${moc.payment.delay-ms:0}") long delayMs) {
        this.simulateError = simulateError;
        this.delayMs = delayMs;
    }

    // Lets tests turn the error on and off without restarting the application.
    public void setSimulateError(boolean simulateError) {
        this.simulateError = simulateError;
    }

    @Override
    public void refund(long orderId, long amount) throws PaymentException {
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (simulateError) {
            throw new PaymentException("The payment gateway did not respond when refunding " + amount + " dong for order " + orderId);
        }
        log.info("Refunded {} dong for order {}", amount, orderId);
    }
}
