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

// Refresh token: đổi lấy cặp mới, token cũ không dùng lại được, dùng lại thì thu hồi cả family, đăng xuất.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RefreshTokenTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbc;

    static String lay(String json, String truong) {
        return json.replaceAll(".*\"" + truong + "\":\"([^\"]+)\".*", "$1");
    }

    String dangNhap() throws Exception {
        return mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"thu-ngan\",\"password\":\"moc-dev-123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    ResultActions doi(String refreshToken) throws Exception {
        return mockMvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"));
    }

    @Test
    void doiDuocCapMoiVaAccessTokenMoiDungDuoc() throws Exception {
        String r1 = lay(dangNhap(), "refreshToken");

        String moi = doi(r1).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(lay(moi, "refreshToken")).isNotEqualTo(r1);
        mockMvc.perform(get("/orders/2").header("Authorization", "Bearer " + lay(moi, "accessToken")))
                .andExpect(status().isOk());
    }

    @Test
    void dungLaiTokenCuThiThuHoiCaFamily() throws Exception {
        String r1 = lay(dangNhap(), "refreshToken");
        String r2 = lay(doi(r1).andReturn().getResponse().getContentAsString(), "refreshToken");

        doi(r1).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.detail").value("Refresh token đã được dùng"));
        // Token mới nhất cũng bị thu hồi: kẻ giữ r1 và người dùng thật đều phải đăng nhập lại.
        doi(r2).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.detail").value("Refresh token đã bị thu hồi"));
    }

    @Test
    void dangXuatThiKhongDoiDuocNua() throws Exception {
        String r1 = lay(dangNhap(), "refreshToken");

        mockMvc.perform(post("/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + r1 + "\"}"))
                .andExpect(status().isNoContent());
        doi(r1).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenBiaThi401() throws Exception {
        doi("khong-phai-token-nao").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Refresh token không tồn tại"));
    }

    @Test
    void databaseChiLuuMaBam() throws Exception {
        String r1 = lay(dangNhap(), "refreshToken");

        Integer coTokenGoc = jdbc.queryForObject("select count(*) from refresh_tokens where token_hash = ?", Integer.class, r1);
        assertThat(coTokenGoc).isZero();
        assertThat(jdbc.queryForList("select token_hash from refresh_tokens", String.class))
                .allSatisfy(h -> assertThat(h).hasSize(64).matches("[0-9a-f]+"));   // SHA-256 dạng hex
    }
}
