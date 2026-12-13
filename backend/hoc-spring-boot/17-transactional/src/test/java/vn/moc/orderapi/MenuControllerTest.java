package vn.moc.orderapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

// Send a fake request through the real DispatcherServlet (no network port is opened) and check the result.
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
class MenuControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void getOneItemByCode() throws Exception {
        mockMvc.perform(get("/menu/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Trà đào"))
                .andExpect(jsonPath("$.price").value(45000));
    }

    @Test
    void unknownItemCodeGives404() throws Exception {
        mockMvc.perform(get("/menu/99")).andExpect(status().isNotFound());
    }

    @Test
    void nonNumericItemCodeGives400() throws Exception {
        mockMvc.perform(get("/menu/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void xmlRequestGives406() throws Exception {
        mockMvc.perform(get("/menu/3").header("Accept", "application/xml"))
                .andExpect(status().isNotAcceptable());
    }
}
