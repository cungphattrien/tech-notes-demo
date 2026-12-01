package vn.moc.orderapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

// Sửa và xóa từng dòng món. KHÔNG có @Transactional (xem bài xử lý lỗi): ta muốn thấy dữ liệu thật đã đổi
// khi đọc lại bằng một request khác. Vì thay đổi được commit thật, test KHÔNG sửa đơn của dữ liệu mẫu
// (các test khác đếm trên dữ liệu đó, xem bài integration test): mỗi test tự tạo đơn của nó, và xóa sau khi xong.
@WithMockUser(username = "thu-ngan")
class DongMonTest extends KiemThuTichHop {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderRepository orders;

    final List<Long> donDaTao = new ArrayList<>();

    // Tạo một đơn mới qua API, trả về JSON của đơn.
    String taoDon(String jsonDon) throws Exception {
        String json = mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(jsonDon))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        donDaTao.add(((Number) JsonPath.read(json, "$.id")).longValue());
        return json;
    }

    @AfterEach
    void xoaDonDaTao() {
        orders.deleteAllById(donDaTao);
    }

    @Test
    void doiSoLuongMotDong() throws Exception {
        // 1 bạc xỉu (món 2, 39.000)
        String don = taoDon("{\"customerName\":\"Hùng\",\"lines\":[{\"menuItemId\":2,\"quantity\":1}]}");
        long id = ((Number) JsonPath.read(don, "$.id")).longValue();
        long lineId = ((Number) JsonPath.read(don, "$.lines[0].id")).longValue();

        mockMvc.perform(patch("/orders/" + id + "/lines/" + lineId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].quantity").value(3))
                .andExpect(jsonPath("$.total").value(117000));

        mockMvc.perform(get("/orders/" + id)).andExpect(jsonPath("$.total").value(117000));
    }

    @Test
    void xoaMotDongConLaiCacDongKhac() throws Exception {
        // 1 cà phê sữa (món 1) và 2 cà phê đen (món 5)
        String don = taoDon("{\"customerName\":\"Lan\",\"lines\":[{\"menuItemId\":1,\"quantity\":1},{\"menuItemId\":5,\"quantity\":2}]}");
        long id = ((Number) JsonPath.read(don, "$.id")).longValue();
        long lineId = ((Number) JsonPath.read(don, "$.lines[0].id")).longValue();

        mockMvc.perform(delete("/orders/" + id + "/lines/" + lineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(1));

        mockMvc.perform(get("/orders/" + id))
                .andExpect(jsonPath("$.lines.length()").value(1))
                .andExpect(jsonPath("$.lines[0].name").value("Cà phê đen"));
    }

    @Test
    void dongKhongThuocDonThi404() throws Exception {
        mockMvc.perform(delete("/orders/5/lines/999999"))   // chỉ đọc đơn 5 của dữ liệu mẫu, không sửa
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy dòng món mã 999999"));
    }
}
