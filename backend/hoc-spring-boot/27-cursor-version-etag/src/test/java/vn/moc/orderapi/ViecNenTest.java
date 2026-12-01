package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import vn.moc.orderapi.email.EmailXacNhan;
import vn.moc.orderapi.lich.DonDepTokenJob;
import vn.moc.orderapi.lich.LichConfig;
import vn.moc.orderapi.lich.NhacDonJob;

// Việc nền: nhắc đơn chờ lâu, dọn refresh token, gửi email sau khi đặt món.
// Lịch bị tắt trong test (moc.lich.bat=false ở KiemThuTichHop): test gọi thẳng method của job, chủ động và lặp lại được.
@WithMockUser(username = "thu-ngan")
class ViecNenTest extends KiemThuTichHop {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    NhacDonJob nhacDon;

    @Autowired
    DonDepTokenJob donDepToken;

    @Autowired
    EmailXacNhan email;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    OrderRepository orders;

    @Autowired
    ApplicationContext context;

    final List<Long> donDaTao = new ArrayList<>();

    long datMon(String json) throws Exception {
        String kq = mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(kq, "$.id")).longValue();
        donDaTao.add(id);
        return id;
    }

    @AfterEach
    void xoaDonDaTao() {
        orders.deleteAllById(donDaTao);              // order_events đi theo nhờ ON DELETE CASCADE
    }

    @Test
    void lichKhongChayTrongTest() {
        assertThat(context.getBeansOfType(LichConfig.class)).isEmpty();
    }

    @Test
    void nhacDonChoQuaMuoiLamPhutVaChiNhacMotLan() throws Exception {
        long id = datMon("{\"customerName\":\"Lan\",\"lines\":[{\"menuItemId\":1,\"quantity\":1}]}");
        jdbc.update("update orders set created_at = created_at - interval '20 minutes' where id = ?", id);

        assertThat(nhacDon.nhac()).isEqualTo(1);
        assertThat(nhacDon.nhac()).isZero();          // lần chạy sau không nhắc lại
        assertThat(jdbc.queryForObject("select count(*) from order_events where order_id = ? and type = 'NHAC_CHO'",
                Long.class, id)).isEqualTo(1);
    }

    @Test
    void donMoiDatChuaToiMuoiLamPhutThiChuaNhac() throws Exception {
        datMon("{\"customerName\":\"Lan\",\"lines\":[{\"menuItemId\":1,\"quantity\":1}]}");

        assertThat(nhacDon.nhac()).isZero();
    }

    @Test
    void donDepXoaTokenHetHan() {
        jdbc.update("""
                insert into refresh_tokens (user_id, token_hash, family, expires_at)
                select id, 'het-han-test', gen_random_uuid(), now() - interval '1 day' from users where username = 'thu-ngan'""");

        assertThat(donDepToken.donDep()).isGreaterThanOrEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from refresh_tokens where token_hash = 'het-han-test'", Long.class))
                .isZero();
    }

    @Test
    void emailGuiSauKhiCommitTrenLuongKhac() throws Exception {
        long id = datMon("{\"customerName\":\"Mai\",\"lines\":[{\"menuItemId\":3,\"quantity\":2}]}");

        // @Async: email chạy trên luồng khác, có thể chưa xong khi request trả về. Chờ tối đa 5 giây.
        await().atMost(Duration.ofSeconds(5)).until(() -> email.daGui().contains(id));
    }

    @Test
    void datMonLoiThiKhongGuiEmail() throws Exception {
        int truoc = email.daGui().size();

        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Mai\",\"lines\":[{\"menuItemId\":999,\"quantity\":1}]}"))
                .andExpect(status().isUnprocessableContent());

        // Không có cách "chờ tới khi một việc KHÔNG xảy ra": chờ một khoảng ngắn rồi kiểm.
        Thread.sleep(500);
        assertThat(email.daGui()).hasSize(truoc);
    }
}
