package vn.moc.orderapi;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

// Beans that exist only in tests (the @Transactional lesson). Before, TransactionalPitfallsTest did @Import this class itself,
// which made a separate context; now IntegrationTestBase imports it for every test, and other tests that do not use it do not mind.
@TestConfiguration(proxyBeanMethods = false)
class ExperimentBean {

    @Bean
    TransactionalPitfallsTest.SelfCall selfCall() {
        return new TransactionalPitfallsTest.SelfCall();
    }

    @Bean
    TransactionalPitfallsTest.CancelThenSwallowError cancelThenSwallowError(OrderRepository orders, EventLogService eventLog) {
        return new TransactionalPitfallsTest.CancelThenSwallowError(orders, eventLog);
    }
}
