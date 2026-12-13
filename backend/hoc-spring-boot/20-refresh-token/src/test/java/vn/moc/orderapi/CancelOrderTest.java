package vn.moc.orderapi;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// POST /orders/{id}/cancel. No @Transactional on the test: check whether the data was really committed or rolled back.
// Sample orders (V2_1): 1002 is NEW, 1003 and 1007 are PAID, 1004 is DONE.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
// Tests that edit the menu or view the event log: run as a manager (the refresh token and authorization lesson).
@WithMockUser(username = "manager", roles = "MANAGER")
class CancelOrderTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    FakePaymentGateway paymentGateway;

    @AfterEach
    void disableErrors() {
        paymentGateway.setSimulateError(false);
    }

    ResultActions cancel(long orderId, String reason) throws Exception {
        return mockMvc.perform(post("/orders/" + orderId + "/cancel").contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"" + reason + "\"}"));
    }

    @Test
    void newOrderCancelNeedsNoRefund() throws Exception {
        cancel(1002, "The customer changed their mind").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(get("/orders/1002/events"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("CANCEL"));
    }

    @Test
    void paidOrderIsRefundedAndWritesTwoLines() throws Exception {
        cancel(1003, "Out of peach tea").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(get("/orders/1003/events"))
                .andExpect(jsonPath("$[*].type").value(contains("CANCEL", "REFUND")));
    }

    @Test
    void paymentFailureKeepsOrderAndKeepsErrorLog() throws Exception {
        paymentGateway.setSimulateError(true);

        cancel(1007, "The customer changed their mind").andExpect(status().isBadGateway());

        // rollbackFor: the cancellation and the "CANCEL" line are rolled back. REQUIRES_NEW: the "REFUND_FAILED" line remains.
        mockMvc.perform(get("/orders/1007")).andExpect(jsonPath("$.status").value("PAID"));
        mockMvc.perform(get("/orders/1007/events"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("REFUND_FAILED"));
    }

    @Test
    void finishedOrderCannotBeCancelled() throws Exception {
        cancel(1004, "Try cancelling").andExpect(status().isConflict());

        mockMvc.perform(get("/orders/1004/events")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void tooLongReasonRejectedEarly() throws Exception {
        cancel(1002, "x".repeat(201)).andExpect(status().isBadRequest());
    }
}
