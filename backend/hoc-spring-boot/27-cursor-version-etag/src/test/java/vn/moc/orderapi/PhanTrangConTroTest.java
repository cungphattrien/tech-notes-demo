package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// Phân trang theo con trỏ phải duyệt hết mọi đơn, không trùng, không sót, kể cả khi có đơn mới chen vào
// giữa chừng. Test này tự đặt đơn mới nên không đoán trước tổng số đơn.
@Transactional                      // đơn đặt thêm trong test được hoàn lại, không làm lệch các test đếm đơn
@WithMockUser(username = "thu-ngan")
class PhanTrangConTroTest extends KiemThuTichHop {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderRepository orders;

    JsonMapper json = JsonMapper.builder().build();

    JsonNode lay(String url) throws Exception {
        String kq = mockMvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(kq);
    }

    @Test
    void duyetHetKhongTrungKhongSotDuDonMoiChenVaoGiuaChung() throws Exception {
        long tong = orders.count();
        List<Long> daThay = new ArrayList<>();
        String conTro = null;
        boolean daChen = false;
        do {
            JsonNode trang = lay("/orders/trang?kichCo=100" + (conTro == null ? "" : "&sau=" + conTro));
            trang.get("noiDung").forEach(d -> daThay.add(d.get("id").asLong()));
            conTro = trang.get("tiepTheo").isNull() ? null : trang.get("tiepTheo").asString();
            if (!daChen) {
                // đơn mới chen vào sau khi đã đọc trang đầu: không được làm lệch các trang sau
                mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Mai\",\"lines\":[{\"menuItemId\":1,\"quantity\":1}]}"))
                        .andExpect(status().isCreated());
                daChen = true;
            }
        } while (conTro != null);

        Set<Long> khacNhau = new HashSet<>(daThay);
        assertThat(khacNhau).hasSameSizeAs(daThay);          // không đơn nào xuất hiện hai lần
        assertThat(daThay).hasSize((int) tong);              // đủ số đơn có lúc bắt đầu duyệt (đơn mới nằm trước con trỏ)
        assertThat(daThay).isSortedAccordingTo(java.util.Comparator.reverseOrder());
    }

    @Test
    void trangCuoiKhongCoConTro() throws Exception {
        long tong = orders.count();
        JsonNode trang = lay("/orders/trang?kichCo=100&sau=" + ConTro.ma(100));
        assertThat(trang.get("noiDung")).hasSize(99);
        assertThat(trang.get("tiepTheo").isNull()).isTrue();
        assertThat(tong).isGreaterThan(100);
    }

    @Test
    void conTroHongThi400() throws Exception {
        mockMvc.perform(get("/orders/trang?sau=khong-phai-con-tro")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/orders/trang?kichCo=0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/orders/trang?kichCo=101")).andExpect(status().isBadRequest());
    }
}
