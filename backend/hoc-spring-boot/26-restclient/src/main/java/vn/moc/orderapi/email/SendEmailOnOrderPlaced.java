package vn.moc.orderapi.email;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Listen to the OrderPlaced event and send the confirmation email.
// AFTER_COMMIT: runs only AFTER the place-order transaction has committed. The order is certainly in the database,
//   and an order that is rolled back (an error midway) never gets an email.
// @Async: runs on another thread, the order request does not wait 2 seconds for the email.
@Component
public class SendEmailOnOrderPlaced {

    private final ConfirmationEmail email;

    public SendEmailOnOrderPlaced(ConfirmationEmail email) {
        this.email = email;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlaced event) {
        email.sendConfirmation(event.orderId());
    }
}
