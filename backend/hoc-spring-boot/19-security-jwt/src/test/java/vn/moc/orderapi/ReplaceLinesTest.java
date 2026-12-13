package vn.moc.orderapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// PUT /orders/{id}/lines: replace all the lines. No @Transactional on the test: check the data that was really committed.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
// These APIs need a login (the Spring Security lesson): the test runs as a staff member who is logged in.
@WithMockUser(username = "cashier")
class ReplaceLinesTest {

    @Autowired
    MockMvc mockMvc;

    long firstItem(long orderId) throws Exception {
        String json = mockMvc.perform(get("/orders/" + orderId)).andReturn().getResponse().getContentAsString();
        return Long.parseLong(json.replaceAll(".*?\"lines\":\\[\\{\"id\":\\d+,\"menuItemId\":(\\d+).*", "$1"));
    }

    @Test
    void replacingWithSameItemAndOtherQuantity() throws Exception {
        long item = firstItem(20);   // keep exactly the items it already has: the case that used to hit the UNIQUE constraint

        mockMvc.perform(put("/orders/20/lines").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[{\"menuItemId\":" + item + ",\"quantity\":4}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(1))
                .andExpect(jsonPath("$.lines[0].quantity").value(4))
                .andExpect(jsonPath("$.lines[0].id").value(Matchers.greaterThan(0)));

        mockMvc.perform(get("/orders/20"))
                .andExpect(jsonPath("$.lines.length()").value(1))
                .andExpect(jsonPath("$.lines[0].quantity").value(4));
    }

    @Test
    void missingItemRollsBackAndKeepsOrder() throws Exception {
        String before = mockMvc.perform(get("/orders/21")).andReturn().getResponse().getContentAsString();

        mockMvc.perform(put("/orders/21/lines").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[{\"menuItemId\":1,\"quantity\":1},{\"menuItemId\":999,\"quantity\":1}]}"))
                .andExpect(status().isUnprocessableContent());

        // The DELETE statements ran (flushed) but the transaction rolled back, so the order is exactly as before.
        mockMvc.perform(get("/orders/21"))
                .andExpect(status().isOk())
                .andExpect(result -> org.assertj.core.api.Assertions
                        .assertThat(result.getResponse().getContentAsString()).isEqualTo(before));
    }
}
