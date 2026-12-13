package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

// The role travels from the database into the JWT (claim "roles"), then from the JWT into hasRole and @PreAuthorize. The real token flow.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthorizationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbc;

    String json(String username, String password) throws Exception {
        return mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    String accessToken(String username, String password) throws Exception {
        return "Bearer " + json(username, password).replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    static final String NEW_ITEM = "{\"name\":\"Trà tắc %s\",\"price\":25000,\"description\":\"Try authorization\"}";

    @Test
    void staffCannotAddItem() throws Exception {
        mockMvc.perform(post("/menu").header("Authorization", accessToken("cashier", "moc-dev-123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_ITEM.formatted("nv")))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanAddItemFromRolesClaim() throws Exception {
        mockMvc.perform(post("/menu").header("Authorization", accessToken("manager", "quan-ly-dev-456"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_ITEM.formatted("ql")))
                .andExpect(status().isCreated());
    }

    @Test
    void preAuthorizeReturns403NotError500() throws Exception {
        mockMvc.perform(get("/orders/2/events").header("Authorization", accessToken("cashier", "moc-dev-123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Not enough permission"));
        mockMvc.perform(get("/orders/2/events").header("Authorization", accessToken("manager", "quan-ly-dev-456")))
                .andExpect(status().isOk());
    }

    @Test
    void menuCanBeViewedWithoutToken() throws Exception {
        mockMvc.perform(get("/menu")).andExpect(status().isOk());
        mockMvc.perform(get("/orders/2")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenCarriesRolesFromDatabase() throws Exception {
        String payload = json("manager", "quan-ly-dev-456").replaceAll(".*\"accessToken\":\"[^.]+\\.([^.]+)\\..*", "$1");
        String decode = new String(java.util.Base64.getUrlDecoder().decode(payload));

        assertThat(decode).contains("\"roles\":[\"MANAGER\"]");
        assertThat(jdbc.queryForObject("select role from users where username = 'manager'", String.class)).isEqualTo("MANAGER");
    }
}
