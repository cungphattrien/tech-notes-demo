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
import vn.moc.orderapi.baomat.JwtProperties;
import vn.moc.orderapi.baomat.TokenService;

// Luồng JWT thật: không có @WithMockUser, mọi request phải tự mang token như client thật.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class BaoMatTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JwtEncoder encoder;

    @Autowired
    JwtProperties jwt;

    @Autowired
    JdbcTemplate jdbc;

    String dangNhap(String username, String password) throws Exception {
        String json = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void khongCoTokenThi401VaVanCoRequestId() throws Exception {
        mockMvc.perform(get("/orders/2"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(header().exists("X-Request-Id"));      // ThoiGianFilter chạy trước Security
    }

    @Test
    void xemThucDonKhongCanDangNhap() throws Exception {
        mockMvc.perform(get("/menu")).andExpect(status().isOk());
    }

    @Test
    void saiMatKhauVaKhongCoTaiKhoanCungMotCauBao() throws Exception {
        for (String body : new String[] {
                "{\"username\":\"thu-ngan\",\"password\":\"sai-roi\"}",
                "{\"username\":\"khong-co\",\"password\":\"sai-roi\"}"}) {
            mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Sai tên đăng nhập hoặc mật khẩu"));
        }
    }

    @Test
    void dangNhapDungThiGoiDuocApi() throws Exception {
        String token = dangNhap("thu-ngan", "moc-dev-123");

        mockMvc.perform(get("/orders/2").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Hùng"));
    }

    @Test
    void tokenBiSuaPayloadThiChuKySai() throws Exception {
        String[] phan = dangNhap("thu-ngan", "moc-dev-123").split("\\.");
        String payloadGia = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"iss\":\"order-api\",\"sub\":\"quan-ly\",\"exp\":4102444800}".getBytes());

        mockMvc.perform(get("/orders/2").header("Authorization", "Bearer " + phan[0] + "." + payloadGia + "." + phan[2]))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("Invalid signature")));
    }

    @Test
    void tokenHetHanBiTuChoi() throws Exception {
        // Token "phát hành" một giờ trước, hạn 15 phút: đã hết hạn 45 phút.
        Clock motGioTruoc = Clock.fixed(Instant.now().minus(Duration.ofHours(1)), ZoneOffset.UTC);
        String token = new TokenService(encoder, jwt, motGioTruoc).taoAccessToken("thu-ngan", vn.moc.orderapi.baomat.VaiTro.NHAN_VIEN).giaTri();

        mockMvc.perform(get("/orders/2").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("Jwt expired")));
    }

    @Test
    void matKhauChiLuuDangBam() {
        String hash = jdbc.queryForObject("select password_hash from users where username = 'thu-ngan'", String.class);

        assertThat(hash).startsWith("{bcrypt}$2a$10$").doesNotContain("moc-dev-123");
    }
}
