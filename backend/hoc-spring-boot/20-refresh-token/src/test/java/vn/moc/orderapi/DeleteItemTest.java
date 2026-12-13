package vn.moc.orderapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

// NO @Transactional: if the test runs in a transaction that is rolled back, the DELETE statement only waits
// inside Hibernate and never reaches PostgreSQL, so the foreign key does not block it and the API returns 204 instead of 409.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
// Tests that edit the menu or view the event log: run as a manager (the refresh token and authorization lesson).
@WithMockUser(username = "manager", roles = "MANAGER")
class DeleteItemTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void deletingItemUsedInOrderReturns409() throws Exception {
        mockMvc.perform(delete("/menu/4"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("The item is in an order and cannot be deleted"));
    }
}
