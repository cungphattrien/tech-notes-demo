package vn.moc.orderapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional // each test runs in a transaction that is rolled back, so the sample data is always the same
// These APIs need a login (the Spring Security lesson): the test runs as a staff member who is logged in.
@WithMockUser(username = "cashier")
class OrderControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void findOrdersByCustomerNamePageByPage() throws Exception {
        // Sample data: Lan has orders 1 and 5, plus 150 orders generated in V2_1 (152 in total)
        mockMvc.perform(get("/orders").param("customer", "Lan").param("size", "5").param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[1].id").value(5))
                .andExpect(jsonPath("$.page.totalElements").value(152))
                .andExpect(jsonPath("$.page.totalPages").value(31));
    }

    @Test
    void defaultIsTwentyNewestOrdersFirst() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(jsonPath("$.content.length()").value(20))
                .andExpect(jsonPath("$.content[0].id").value(1206))
                .andExpect(jsonPath("$.page.size").value(20));
    }

    @Test
    void pageNeverExceedsOneHundred() throws Exception {
        mockMvc.perform(get("/orders").param("size", "100000"))
                .andExpect(jsonPath("$.content.length()").value(100))
                .andExpect(jsonPath("$.page.size").value(100));
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")   // this test changes an item price: it needs manager permission
    void placeOrderTakesCurrentPriceWhileOldOrderKeepsOldPrice() throws Exception {
        // Trà đào (item 3) goes up to 49,000
        mockMvc.perform(put("/menu/3").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Trà đào\",\"price\":49000}"))
                .andExpect(status().isOk());

        // The new order uses the new price
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Mai\",\"lines\":[{\"menuItemId\":3,\"quantity\":2}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lines[0].unitPrice").value(49000))
                .andExpect(jsonPath("$.total").value(98000));

        // Mai's old order number 3 keeps the price from when it was placed
        mockMvc.perform(get("/orders/3"))
                .andExpect(jsonPath("$.lines[0].unitPrice").value(45000))
                .andExpect(jsonPath("$.total").value(170000));
    }
}
