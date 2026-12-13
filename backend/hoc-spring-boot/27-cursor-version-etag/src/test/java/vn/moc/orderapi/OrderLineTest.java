package vn.moc.orderapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

// Edit and delete single lines. NO @Transactional (see the error-handling lesson): we want to see that the real data changed
// when read back by another request. Because the change is really committed, the test does NOT edit an order of the sample data
// (other tests count on that data, see the integration test lesson): each test creates its own order and deletes it when done.
@WithMockUser(username = "cashier")
class OrderLineTest extends IntegrationTestBase {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderRepository orders;

    final List<Long> createdOrder = new ArrayList<>();

    // Create a new order through the API and return the JSON of the order.
    String createOrder(String orderJson) throws Exception {
        String json = mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(orderJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        createdOrder.add(((Number) JsonPath.read(json, "$.id")).longValue());
        return json;
    }

    @AfterEach
    void deleteCreatedOrder() {
        orders.deleteAllById(createdOrder);
    }

    @Test
    void changeQuantityOfOneLine() throws Exception {
        // 1 bạc xỉu (item 2, 39,000)
        String order = createOrder("{\"customerName\":\"Hùng\",\"lines\":[{\"menuItemId\":2,\"quantity\":1}]}");
        long id = ((Number) JsonPath.read(order, "$.id")).longValue();
        long lineId = ((Number) JsonPath.read(order, "$.lines[0].id")).longValue();

        mockMvc.perform(patch("/orders/" + id + "/lines/" + lineId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].quantity").value(3))
                .andExpect(jsonPath("$.total").value(117000));

        mockMvc.perform(get("/orders/" + id)).andExpect(jsonPath("$.total").value(117000));
    }

    @Test
    void deletingOneLineKeepsOtherLines() throws Exception {
        // 1 cà phê sữa (item 1) and 2 cà phê đen (item 5)
        String order = createOrder("{\"customerName\":\"Lan\",\"lines\":[{\"menuItemId\":1,\"quantity\":1},{\"menuItemId\":5,\"quantity\":2}]}");
        long id = ((Number) JsonPath.read(order, "$.id")).longValue();
        long lineId = ((Number) JsonPath.read(order, "$.lines[0].id")).longValue();

        mockMvc.perform(delete("/orders/" + id + "/lines/" + lineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(1));

        mockMvc.perform(get("/orders/" + id))
                .andExpect(jsonPath("$.lines.length()").value(1))
                .andExpect(jsonPath("$.lines[0].name").value("Cà phê đen"));
    }

    @Test
    void lineOfAnotherOrderGives404() throws Exception {
        mockMvc.perform(delete("/orders/5/lines/999999"))   // only reads order 5 of the sample data, without changing it
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Not found order line code 999999"));
    }
}
