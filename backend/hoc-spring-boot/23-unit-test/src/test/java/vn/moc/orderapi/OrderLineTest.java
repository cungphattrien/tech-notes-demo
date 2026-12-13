package vn.moc.orderapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

// Edit and delete single lines. NO @Transactional (see the error-handling lesson): we want to see that the real data changed
// when read back by another request. Each test uses a different order from the sample data.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
// These APIs need a login (the Spring Security lesson): the test runs as a staff member who is logged in.
@WithMockUser(username = "cashier")
class OrderLineTest {

    @Autowired
    MockMvc mockMvc;

    long firstLineId(long orderId) throws Exception {
        MvcResult kq = mockMvc.perform(get("/orders/" + orderId)).andReturn();
        String json = kq.getResponse().getContentAsString();
        return Long.parseLong(json.replaceAll(".*?\"lines\":\\[\\{\"id\":(\\d+).*", "$1"));
    }

    @Test
    void changeQuantityOfOneLine() throws Exception {
        // Hùng's order 2: 1 bạc xỉu 39,000
        long lineId = firstLineId(2);

        mockMvc.perform(patch("/orders/2/lines/" + lineId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].quantity").value(3))
                .andExpect(jsonPath("$.total").value(117000));

        mockMvc.perform(get("/orders/2")).andExpect(jsonPath("$.total").value(117000));
    }

    @Test
    void deletingOneLineKeepsOtherLines() throws Exception {
        // Lan's order 5: 1 cà phê sữa 35,000 and 2 cà phê đen 29,000
        long lineId = firstLineId(5);

        mockMvc.perform(delete("/orders/5/lines/" + lineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(1));

        mockMvc.perform(get("/orders/5"))
                .andExpect(jsonPath("$.lines.length()").value(1))
                .andExpect(jsonPath("$.lines[0].name").value("Cà phê đen"));
    }

    @Test
    void lineOfAnotherOrderGives404() throws Exception {
        mockMvc.perform(delete("/orders/5/lines/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Not found order line code 999999"));
    }
}
