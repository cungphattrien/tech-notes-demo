package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import vn.moc.orderapi.email.ConfirmationEmail;
import vn.moc.orderapi.schedule.TokenCleanupJob;
import vn.moc.orderapi.schedule.ScheduleConfig;
import vn.moc.orderapi.schedule.OrderReminderJob;

// Background work: remind about long-waiting orders, clean up refresh tokens, send email after placing an order.
// The schedule is turned off in tests (moc.schedule.enabled=false in IntegrationTestBase): the test calls the job's method directly, on purpose and repeatably.
@WithMockUser(username = "cashier")
class BackgroundJobTest extends IntegrationTestBase {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderReminderJob remindOrder;

    @Autowired
    TokenCleanupJob cleanUpTokens;

    @Autowired
    ConfirmationEmail email;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    OrderRepository orders;

    @Autowired
    ApplicationContext context;

    final List<Long> createdOrder = new ArrayList<>();

    long placeOrder(String json) throws Exception {
        String kq = mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(kq, "$.id")).longValue();
        createdOrder.add(id);
        return id;
    }

    @AfterEach
    void deleteCreatedOrder() {
        orders.deleteAllById(createdOrder);              // order_events goes along thanks to ON DELETE CASCADE
    }

    @Test
    void scheduleDoesNotRunInTests() {
        assertThat(context.getBeansOfType(ScheduleConfig.class)).isEmpty();
    }

    @Test
    void remindsOrderWaitingOverFifteenMinutesOnlyOnce() throws Exception {
        long id = placeOrder("{\"customerName\":\"Lan\",\"lines\":[{\"menuItemId\":1,\"quantity\":1}]}");
        jdbc.update("update orders set created_at = created_at - interval '20 minutes' where id = ?", id);

        assertThat(remindOrder.remind()).isEqualTo(1);
        assertThat(remindOrder.remind()).isZero();          // the next run does not remind again
        assertThat(jdbc.queryForObject("select count(*) from order_events where order_id = ? and type = 'WAITING_REMINDER'",
                Long.class, id)).isEqualTo(1);
    }

    @Test
    void orderPlacedLessThanFifteenMinutesAgoIsNotReminded() throws Exception {
        placeOrder("{\"customerName\":\"Lan\",\"lines\":[{\"menuItemId\":1,\"quantity\":1}]}");

        assertThat(remindOrder.remind()).isZero();
    }

    @Test
    void cleanUpDeletesExpiredTokens() {
        jdbc.update("""
                insert into refresh_tokens (user_id, token_hash, family, expires_at)
                select id, 'expired-test', gen_random_uuid(), now() - interval '1 day' from users where username = 'cashier'""");

        assertThat(cleanUpTokens.cleanUp()).isGreaterThanOrEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from refresh_tokens where token_hash = 'expired-test'", Long.class))
                .isZero();
    }

    @Test
    void emailSentAfterCommitOnAnotherThread() throws Exception {
        long id = placeOrder("{\"customerName\":\"Mai\",\"lines\":[{\"menuItemId\":3,\"quantity\":2}]}");

        // @Async: the email runs on another thread and may not be done when the request returns. Wait at most 5 seconds.
        await().atMost(Duration.ofSeconds(5)).until(() -> email.sent().contains(id));
    }

    @Test
    void failedPlaceOrderSendsNoEmail() throws Exception {
        int before = email.sent().size();

        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Mai\",\"lines\":[{\"menuItemId\":999,\"quantity\":1}]}"))
                .andExpect(status().isUnprocessableContent());

        // There is no way to "wait until something does NOT happen": wait a short while and then check.
        Thread.sleep(500);
        assertThat(email.sent()).hasSize(before);
    }
}
