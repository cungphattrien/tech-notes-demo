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
import org.springframework.test.web.servlet.ResultActions;

// Refresh token: exchange for a new pair, the old token cannot be reused, reuse revokes the whole family, logout.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RefreshTokenTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbc;

    static String extract(String json, String field) {
        return json.replaceAll(".*\"" + field + "\":\"([^\"]+)\".*", "$1");
    }

    String login() throws Exception {
        return mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"cashier\",\"password\":\"moc-dev-123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    ResultActions refresh(String refreshToken) throws Exception {
        return mockMvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"));
    }

    @Test
    void refreshIssuesNewTokensAndNewAccessTokenWorks() throws Exception {
        String r1 = extract(login(), "refreshToken");

        String created = refresh(r1).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(extract(created, "refreshToken")).isNotEqualTo(r1);
        mockMvc.perform(get("/orders/2").header("Authorization", "Bearer " + extract(created, "accessToken")))
                .andExpect(status().isOk());
    }

    @Test
    void reusingOldTokenRevokesWholeFamily() throws Exception {
        String r1 = extract(login(), "refreshToken");
        String r2 = extract(refresh(r1).andReturn().getResponse().getContentAsString(), "refreshToken");

        refresh(r1).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.detail").value("The refresh token has already been used"));
        // The newest token is revoked too: the one holding r1 and the real user must both log in again.
        refresh(r2).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.detail").value("The refresh token has been revoked"));
    }

    @Test
    void afterLogoutRefreshNoLongerWorks() throws Exception {
        String r1 = extract(login(), "refreshToken");

        mockMvc.perform(post("/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + r1 + "\"}"))
                .andExpect(status().isNoContent());
        refresh(r1).andExpect(status().isUnauthorized());
    }

    @Test
    void forgedTokenGives401() throws Exception {
        refresh("not-a-token").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("The refresh token does not exist"));
    }

    @Test
    void databaseStoresOnlyTheHash() throws Exception {
        String r1 = extract(login(), "refreshToken");

        Integer hasOriginalToken = jdbc.queryForObject("select count(*) from refresh_tokens where token_hash = ?", Integer.class, r1);
        assertThat(hasOriginalToken).isZero();
        assertThat(jdbc.queryForList("select token_hash from refresh_tokens", String.class))
                .allSatisfy(h -> assertThat(h).hasSize(64).matches("[0-9a-f]+"));   // SHA-256 in hex
    }
}
