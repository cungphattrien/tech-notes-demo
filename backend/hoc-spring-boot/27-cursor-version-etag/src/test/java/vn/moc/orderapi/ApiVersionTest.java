package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

// Two versions of GET /orders/{id}: 1.0 (total is a number) and 2.0 (total is {amount, unit}).
@WithMockUser(username = "cashier")
class ApiVersionTest extends IntegrationTestBase {

    // The old kitchen screen: reads the order into this record, total is an integer.
    record OldOrder(long id, String customerName, long total) {
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    void withoutHeaderGetsV1() throws Exception {
        mockMvc.perform(get("/orders/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(170000));
    }

    @Test
    void requestingV2ReturnsTotalWithUnit() throws Exception {
        mockMvc.perform(get("/orders/3").header("API-Version", "2.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total.amount").value(170000))
                .andExpect(jsonPath("$.total.unit").value("VND"));
    }

    @Test
    void v1ReportsDeprecationButV2DoesNot() throws Exception {
        mockMvc.perform(get("/orders/3"))
                .andExpect(header().exists("Deprecation"))
                .andExpect(header().exists("Sunset"))
                .andExpect(header().exists("Link"));
        mockMvc.perform(get("/orders/3").header("API-Version", "2.0"))
                .andExpect(header().doesNotExist("Deprecation"));
    }

    @Test
    void missingVersionGives400() throws Exception {
        for (String v : new String[] {"3.0", "1.5", "abc"}) {
            mockMvc.perform(get("/orders/3").header("API-Version", v)).andExpect(status().isBadRequest());
        }
    }

    // Why not change OrderResponse directly: an old client reads total as a number and breaks on an object.
    @Test
    void oldClientReadsV1ButBreaksOnV2() throws Exception {
        JsonMapper mapper = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
        String v1 = mockMvc.perform(get("/orders/3")).andReturn().getResponse().getContentAsString();
        String v2 = mockMvc.perform(get("/orders/3").header("API-Version", "2.0")).andReturn().getResponse().getContentAsString();

        assertThat(mapper.readValue(v1, OldOrder.class).total()).isEqualTo(170000);
        assertThatThrownBy(() -> mapper.readValue(v2, OldOrder.class))
                .satisfies(e -> System.out.println("OLD CLIENT BROKEN: " + e.getMessage().lines().findFirst().orElse("")));
    }
}
