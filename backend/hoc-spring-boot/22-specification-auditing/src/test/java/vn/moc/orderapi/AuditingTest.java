package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import vn.moc.orderapi.dto.OrderResponse;

// Auditing: who created and who last edited the order. No @Transactional: every service call really commits,
// so INSERT and UPDATE really run and auditing is called as when the application runs.
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class AuditingTest {

    @Autowired
    OrderService service;

    @Autowired
    OrderRepository orders;

    // The order created in this test (committed): deleted after each test so other tests still see the right sample data.
    final List<Long> createdOrder = new ArrayList<>();

    OrderResponse placeOrder(String customer) {
        OrderResponse created = service.placeOrder(customer, List.of(new OrderService.OrderedLine(1, 1)));
        createdOrder.add(created.id());
        return created;
    }

    // Switch the logged-in user midway (@WithMockUser gives only one user for the whole test).
    static void login(String ten) {
        SecurityContextHolder.setContext(new SecurityContextImpl(
                new UsernamePasswordAuthenticationToken(ten, null, List.of())));
    }

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
        orders.deleteAllById(createdOrder);
    }

    @Test
    void createOrderRecordsCreatorAndTime() {
        login("cashier");

        OrderResponse created = placeOrder("Minh");

        assertThat(created.createdBy()).isEqualTo("cashier");
        assertThat(created.createdAt()).isNotNull();
        assertThat(created.updatedBy()).isEqualTo("cashier");
    }

    @Test
    void changingQuantityRecordsLastModifier() {
        login("cashier");
        OrderResponse created = placeOrder("Minh");

        login("manager");
        OrderResponse returned = service.changeQuantity(created.id(), created.lines().get(0).id(), 3);
        OrderResponse reloaded = service.viewOrder(created.id());

        // The response of the edit itself must be right too (without a flush before building the DTO it would still say thu-ngan).
        assertThat(returned.updatedBy()).isEqualTo("manager");

        // Without changed() in Order, only the order_lines table changes: updatedBy is still thu-ngan.
        assertThat(reloaded.updatedBy()).isEqualTo("manager");
        assertThat(reloaded.updatedAt()).isAfter(created.updatedAt());
        assertThat(reloaded.createdBy()).isEqualTo("cashier");   // the creator does not change
        // the database stores microseconds, Java creates nanoseconds: compare approximately within 1 millisecond
        assertThat(reloaded.createdAt()).isCloseTo(created.createdAt(), within(1, ChronoUnit.MILLIS));
    }

    @Test
    void notLoggedInRecordsNoName() {
        OrderResponse created = placeOrder("Minh");

        assertThat(created.createdBy()).isNull();
        assertThat(created.createdAt()).isNotNull();
    }
}
