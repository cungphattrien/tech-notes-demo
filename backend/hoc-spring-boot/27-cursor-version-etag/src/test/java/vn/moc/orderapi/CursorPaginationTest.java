package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// Cursor pagination must walk through every order, with no duplicate and no gap, even when new orders are inserted
// midway. This test places its own new order so it cannot predict the total number of orders.
@Transactional                      // the order placed in the test is restored, so it does not skew tests that count orders
@WithMockUser(username = "cashier")
class CursorPaginationTest extends IntegrationTestBase {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderRepository orders;

    JsonMapper json = JsonMapper.builder().build();

    JsonNode extract(String url) throws Exception {
        String kq = mockMvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(kq);
    }

    @Test
    void fullTraversalHasNoDuplicatesNoGapsEvenWhenNewOrdersInsertMidway() throws Exception {
        long total = orders.count();
        List<Long> replaced = new ArrayList<>();
        String cursor = null;
        boolean inserted = false;
        do {
            JsonNode page = extract("/orders/page?size=100" + (cursor == null ? "" : "&after=" + cursor));
            page.get("content").forEach(d -> replaced.add(d.get("id").asLong()));
            cursor = page.get("next").isNull() ? null : page.get("next").asString();
            if (!inserted) {
                // a new order inserted after the first page was read: it must not shift the later pages
                mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Mai\",\"lines\":[{\"menuItemId\":1,\"quantity\":1}]}"))
                        .andExpect(status().isCreated());
                inserted = true;
            }
        } while (cursor != null);

        Set<Long> different = new HashSet<>(replaced);
        assertThat(different).hasSameSizeAs(replaced);          // no order appears twice
        assertThat(replaced).hasSize((int) total);              // as many orders as there were when the walk began (the new order lies before the cursor)
        assertThat(replaced).isSortedAccordingTo(java.util.Comparator.reverseOrder());
    }

    @Test
    void lastPageHasNoCursor() throws Exception {
        long total = orders.count();
        JsonNode page = extract("/orders/page?size=100&after=" + Cursor.ma(100));
        assertThat(page.get("content")).hasSize(99);
        assertThat(page.get("next").isNull()).isTrue();
        assertThat(total).isGreaterThan(100);
    }

    @Test
    void brokenCursorGives400() throws Exception {
        mockMvc.perform(get("/orders/page?after=not-a-cursor")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/orders/page?size=0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/orders/page?size=101")).andExpect(status().isBadRequest());
    }
}
