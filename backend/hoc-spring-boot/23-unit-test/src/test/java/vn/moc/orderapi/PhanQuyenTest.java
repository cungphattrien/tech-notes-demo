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

// Vai trò đi từ database vào JWT (claim "roles"), rồi từ JWT vào hasRole và @PreAuthorize. Luồng token thật.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PhanQuyenTest {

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

    static final String MON_MOI = "{\"name\":\"Trà tắc %s\",\"price\":25000,\"description\":\"Thử phân quyền\"}";

    @Test
    void nhanVienKhongThemDuocMon() throws Exception {
        mockMvc.perform(post("/menu").header("Authorization", accessToken("thu-ngan", "moc-dev-123"))
                        .contentType(MediaType.APPLICATION_JSON).content(MON_MOI.formatted("nv")))
                .andExpect(status().isForbidden());
    }

    @Test
    void quanLyThemDuocMonNhoClaimRoles() throws Exception {
        mockMvc.perform(post("/menu").header("Authorization", accessToken("quan-ly", "quan-ly-dev-456"))
                        .contentType(MediaType.APPLICATION_JSON).content(MON_MOI.formatted("ql")))
                .andExpect(status().isCreated());
    }

    @Test
    void preAuthorizeTra403ChuKhongPhai500() throws Exception {
        mockMvc.perform(get("/orders/2/events").header("Authorization", accessToken("thu-ngan", "moc-dev-123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Không đủ quyền"));
        mockMvc.perform(get("/orders/2/events").header("Authorization", accessToken("quan-ly", "quan-ly-dev-456")))
                .andExpect(status().isOk());
    }

    @Test
    void ngoaiThucDonVanXemDuocKhongCanToken() throws Exception {
        mockMvc.perform(get("/menu")).andExpect(status().isOk());
        mockMvc.perform(get("/orders/2")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenMangVaiTroCuaDatabase() throws Exception {
        String payload = json("quan-ly", "quan-ly-dev-456").replaceAll(".*\"accessToken\":\"[^.]+\\.([^.]+)\\..*", "$1");
        String giaiMa = new String(java.util.Base64.getUrlDecoder().decode(payload));

        assertThat(giaiMa).contains("\"roles\":[\"QUAN_LY\"]");
        assertThat(jdbc.queryForObject("select role from users where username = 'quan-ly'", String.class)).isEqualTo("QUAN_LY");
    }
}
