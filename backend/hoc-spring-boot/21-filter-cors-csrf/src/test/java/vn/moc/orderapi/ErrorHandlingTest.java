package vn.moc.orderapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

// Each kind of error has the right HTTP status and the same ProblemDetail format (application/problem+json).
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
// Tests that edit the menu or view the event log: run as a manager (the refresh token and authorization lesson).
@WithMockUser(username = "manager", roles = "MANAGER")
class ErrorHandlingTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void invalidDataReturns400WithFieldList() throws Exception {
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"\",\"lines\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid data"))
                .andExpect(jsonPath("$.errors.length()").value(2));
    }

    @Test
    void missingItemReturns422() throws Exception {
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Mai\",\"lines\":[{\"menuItemId\":99,\"quantity\":1}]}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.menuItemId").value(99));
    }

    @Test
    void missingOrderReturns404WithBody() throws Exception {
        mockMvc.perform(get("/orders/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Not found order code 99999"));
    }

    @Test
    void sortByUnknownFieldReturns400() throws Exception {
        mockMvc.perform(get("/orders").param("sort", "doesNotExist"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Cannot sort by field 'doesNotExist'"));
    }

    @Test
    void duplicateItemNameReturns409() throws Exception {
        mockMvc.perform(post("/menu").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Trà đào\",\"price\":45000}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("An item with this name is already on the menu"));
    }

    @Test
    void brokenJsonGives400WithMessage() throws Exception {
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("{\"customerName\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Unreadable JSON"));
    }

    @Test
    void everyErrorHasRequestId() throws Exception {
        mockMvc.perform(get("/orders/99999"))
                .andExpect(jsonPath("$.requestId").exists());
    }
}
