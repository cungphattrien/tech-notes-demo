package vn.moc.orderapi.email;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.Order;
import vn.moc.orderapi.OrderRepository;
import vn.moc.orderapi.errors.NotFoundException;

// Send the order confirmation email: SIMULATED (the demo sends no real email). Read the order from the database to compose the content,
// then "send" it after moc.email.delay (2 seconds by default), like a slow mail server.
@Service
public class ConfirmationEmail {

    private static final Logger log = LoggerFactory.getLogger(ConfirmationEmail.class);

    private final OrderRepository orders;
    private final Duration delay;
    // The codes of orders an email was sent for: for tests to check. CopyOnWriteArrayList: safe when several threads add at once.
    private final List<Long> sent = new CopyOnWriteArrayList<>();

    public ConfirmationEmail(OrderRepository orders, @Value("${moc.email.delay:2s}") Duration delay) {
        this.orders = orders;
        this.delay = delay;
    }

    @Transactional(readOnly = true)
    public void sendConfirmation(long orderId) {
        Order order = orders.findFull(orderId).orElseThrow(() -> new NotFoundException("order", orderId));
        String content = "The Mộc shop received order " + orderId + " of " + order.getCustomerName() + ": " + order.getTotal() + " dong";
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        sent.add(orderId);
        log.info("Email sent: {}", content);
    }

    public List<Long> sent() {
        return List.copyOf(sent);
    }
}
