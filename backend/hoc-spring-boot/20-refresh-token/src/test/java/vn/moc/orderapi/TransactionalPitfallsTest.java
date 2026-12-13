package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.UnexpectedRollbackException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

// Two traps of @Transactional, each in a test-only experiment bean.
@SpringBootTest
@Import({TestcontainersConfiguration.class, TransactionalPitfallsTest.ExperimentBeans.class})
class TransactionalPitfallsTest {

    @TestConfiguration
    static class ExperimentBeans {

        @Bean
        SelfCall selfCall() {
            return new SelfCall();
        }

        @Bean
        CancelThenSwallowError cancelThenSwallowError(OrderRepository orders, EventLogService eventLog) {
            return new CancelThenSwallowError(orders, eventLog);
        }
    }

    // Record the name of the transaction running at each step.
    static class SelfCall {

        @Transactional
        public List<String> outer() {
            List<String> ten = new ArrayList<>();
            ten.add("outer: " + TransactionSynchronizationManager.getCurrentTransactionName());
            ten.add(inner());                       // this.inner(): does not go through the proxy
            return ten;
        }

        @Transactional(propagation = Propagation.REQUIRES_NEW)
        public String inner() {
            return "inner: " + TransactionSynchronizationManager.getCurrentTransactionName();
        }
    }

    // Cancel the order then write a log; if writing the log fails it is "ignored", because we do not want the log to break the cancellation.
    static class CancelThenSwallowError {

        private final OrderRepository orders;
        private final EventLogService eventLog;

        CancelThenSwallowError(OrderRepository orders, EventLogService eventLog) {
            this.orders = orders;
            this.eventLog = eventLog;
        }

        @Transactional
        public void cancel(long orderId, String note, boolean independent) {
            orders.findById(orderId).orElseThrow().cancel();
            try {
                if (independent) {
                    eventLog.logIndependently(orderId, "CANCEL", note);    // REQUIRES_NEW
                } else {
                    eventLog.log(orderId, "CANCEL", note);          // REQUIRED: join this transaction
                }
            } catch (RuntimeException e) {
                System.out.println("===== error swallowed: " + e.getClass().getSimpleName());
            }
        }
    }

    @Autowired
    SelfCall selfCall;

    @Autowired
    CancelThenSwallowError cancelThenSwallowError;

    @Autowired
    OrderRepository orders;

    @Test
    void selfCallIgnoresRequiresNew() {
        List<String> ten = selfCall.outer();
        System.out.println("===== calling outer(): " + ten);
        System.out.println("===== calling inner() from outside: " + selfCall.inner());

        assertThat(ten.get(1)).endsWith("SelfCall.outer");     // still the transaction of outer
        assertThat(selfCall.inner()).endsWith("SelfCall.inner");
    }

    @Test
    void swallowingErrorOfRequiredMethodTurnsCommitIntoRollback() {
        String tooLong = "x".repeat(250);                            // the note column holds only 200 characters

        assertThatThrownBy(() -> cancelThenSwallowError.cancel(1010, tooLong, false))
                .isInstanceOf(UnexpectedRollbackException.class)
                .hasMessageContaining("rollback-only")
                .satisfies(e -> System.out.println("===== " + e));
        assertThat(orders.findById(1010L).orElseThrow().getStatus()).isEqualTo(OrderStatus.NEW);
    }

    @Test
    void swallowingErrorOfRequiresNewMethodLetsMainWorkFinish() {
        cancelThenSwallowError.cancel(1014, "x".repeat(250), true);

        assertThat(orders.findById(1014L).orElseThrow().getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }
}
