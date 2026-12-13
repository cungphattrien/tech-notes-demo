package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;

// The filter chain of order-api, CORS for the ordering page, and 401/403 errors from the filter with a ProblemDetail body.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class FilterCorsCsrfTest {

    static final String ORDER_PAGE = "http://localhost:5173";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    FilterChainProxy springSecurity;

    String accessToken() throws Exception {
        String json = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"cashier\",\"password\":\"moc-dev-123\"}"))
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void filterChainHasCorsBeforeBearerAndNoCsrf() {
        List<String> ten = springSecurity.getFilterChains().get(0).getFilters().stream()
                .map(f -> f.getClass().getSimpleName())
                .toList();
        System.out.println("===== " + ten.size() + " filter: " + ten);

        assertThat(ten).contains("CorsFilter", "BearerTokenAuthenticationFilter", "AuthorizationFilter")
                .doesNotContain("CsrfFilter");
        assertThat(ten.indexOf("CorsFilter")).isLessThan(ten.indexOf("BearerTokenAuthenticationFilter"));
        assertThat(ten.getLast()).isEqualTo("AuthorizationFilter");
    }

    @Test
    void preflightFromOrderPageIsAnsweredWithoutToken() throws Exception {
        mockMvc.perform(options("/orders/2")
                        .header("Origin", ORDER_PAGE)
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ORDER_PAGE))
                .andExpect(header().string("Access-Control-Max-Age", "3600"));
    }

    @Test
    void foreignOriginIsRejected() throws Exception {
        mockMvc.perform(options("/orders/2")
                        .header("Origin", "https://unknown-site.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void realResponseHasHeadersForBrowserAndReadableRequestId() throws Exception {
        mockMvc.perform(get("/orders/2").header("Origin", ORDER_PAGE).header("Authorization", accessToken()))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ORDER_PAGE))
                .andExpect(header().string("Access-Control-Expose-Headers", org.hamcrest.Matchers.containsString("X-Request-Id")));
    }

    @Test
    void error401FromFilterHasProblemDetailBody() throws Exception {
        mockMvc.perform(get("/orders/2"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Login required"))
                .andExpect(jsonPath("$.requestId").exists())
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Bearer")));
    }

    @Test
    void error403FromUrlRuleHasProblemDetailBody() throws Exception {
        mockMvc.perform(post("/menu").header("Authorization", accessToken()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Trà tắc\",\"price\":25000,\"description\":\"Try\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Not enough permission"))
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.containsString("insufficient_scope")));
    }

    @Test
    void postNeedsNoCsrfTokenBecauseApiUsesBearerToken() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"cashier\",\"password\":\"moc-dev-123\"}"))
                .andExpect(status().isOk());
    }
}
