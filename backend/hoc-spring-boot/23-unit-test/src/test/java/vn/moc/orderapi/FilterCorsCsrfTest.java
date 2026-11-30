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

// Chuỗi filter của order-api, CORS cho trang đặt món, lỗi 401/403 từ filter có thân ProblemDetail.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class FilterCorsCsrfTest {

    static final String TRANG_DAT_MON = "http://localhost:5173";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    FilterChainProxy springSecurity;

    String accessToken() throws Exception {
        String json = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"thu-ngan\",\"password\":\"moc-dev-123\"}"))
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void chuoiFilterCoCorsTruocBearerVaKhongCoCsrf() {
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
    void preflightTuTrangDatMonDuocTraLoiKhongCanToken() throws Exception {
        mockMvc.perform(options("/orders/2")
                        .header("Origin", TRANG_DAT_MON)
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", TRANG_DAT_MON))
                .andExpect(header().string("Access-Control-Max-Age", "3600"));
    }

    @Test
    void originLaBiTuChoi() throws Exception {
        mockMvc.perform(options("/orders/2")
                        .header("Origin", "https://trang-la.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void responseThatCoHeaderChoTrinhDuyetVaDocDuocRequestId() throws Exception {
        mockMvc.perform(get("/orders/2").header("Origin", TRANG_DAT_MON).header("Authorization", accessToken()))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", TRANG_DAT_MON))
                .andExpect(header().string("Access-Control-Expose-Headers", org.hamcrest.Matchers.containsString("X-Request-Id")));
    }

    @Test
    void loi401TuFilterCoThanProblemDetail() throws Exception {
        mockMvc.perform(get("/orders/2"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Cần đăng nhập"))
                .andExpect(jsonPath("$.requestId").exists())
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Bearer")));
    }

    @Test
    void loi403TuLuatUrlCoThanProblemDetail() throws Exception {
        mockMvc.perform(post("/menu").header("Authorization", accessToken()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Trà tắc\",\"price\":25000,\"description\":\"Thử\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Không đủ quyền"))
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.containsString("insufficient_scope")));
    }

    @Test
    void postKhongCanCsrfTokenViApiDungBearerToken() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"thu-ngan\",\"password\":\"moc-dev-123\"}"))
                .andExpect(status().isOk());
    }
}
