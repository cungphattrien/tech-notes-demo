package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import vn.moc.orderapi.security.JwtProperties;
import vn.moc.orderapi.security.TokenService;

// The real JWT flow: no @WithMockUser, every request carries its own token like a real client.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SecurityTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JwtEncoder encoder;

    @Autowired
    JwtProperties jwt;

    @Autowired
    JdbcTemplate jdbc;

    String login(String username, String password) throws Exception {
        String json = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void noTokenGives401AndStillHasRequestId() throws Exception {
        mockMvc.perform(get("/orders/2"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(header().exists("X-Request-Id"));      // TimingFilter runs before Security
    }

    @Test
    void viewingMenuNeedsNoLogin() throws Exception {
        mockMvc.perform(get("/menu")).andExpect(status().isOk());
    }

    @Test
    void wrongPasswordAndUnknownAccountGiveSameMessage() throws Exception {
        for (String body : new String[] {
                "{\"username\":\"cashier\",\"password\":\"wrong-password\"}",
                "{\"username\":\"nobody\",\"password\":\"wrong-password\"}"}) {
            mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Wrong username or password"));
        }
    }

    @Test
    void correctLoginCanCallApi() throws Exception {
        String token = login("cashier", "moc-dev-123");

        mockMvc.perform(get("/orders/2").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Hùng"));
    }

    @Test
    void tokenWithTamperedPayloadHasBadSignature() throws Exception {
        String[] part = login("cashier", "moc-dev-123").split("\\.");
        String forgedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"iss\":\"order-api\",\"sub\":\"manager\",\"exp\":4102444800}".getBytes());

        mockMvc.perform(get("/orders/2").header("Authorization", "Bearer " + part[0] + "." + forgedPayload + "." + part[2]))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("Invalid signature")));
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        // A token "issued" one hour ago with a 15 minute lifetime: expired 45 minutes ago.
        Clock oneHourAgo = Clock.fixed(Instant.now().minus(Duration.ofHours(1)), ZoneOffset.UTC);
        String token = new TokenService(encoder, jwt, oneHourAgo).createAccessToken("cashier", vn.moc.orderapi.security.Role.STAFF).value();

        mockMvc.perform(get("/orders/2").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("Jwt expired")));
    }

    @Test
    void passwordStoredOnlyAsHash() {
        String hash = jdbc.queryForObject("select password_hash from users where username = 'cashier'", String.class);

        assertThat(hash).startsWith("{bcrypt}$2a$10$").doesNotContain("moc-dev-123");
    }
}
