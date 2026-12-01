package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

// Hai phiên bản của GET /orders/{id}: 1.0 (total là số) và 2.0 (total là {soTien, donVi}).
@WithMockUser(username = "thu-ngan")
class PhienBanApiTest extends KiemThuTichHop {

    // Màn hình pha chế cũ: đọc đơn thành record này, total là một số nguyên.
    record OrderCu(long id, String customerName, long total) {
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    void khongGuiHeaderThiNhanBan1() throws Exception {
        mockMvc.perform(get("/orders/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(170000));
    }

    @Test
    void guiBan2ThiTotalCoDonVi() throws Exception {
        mockMvc.perform(get("/orders/3").header("API-Version", "2.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total.soTien").value(170000))
                .andExpect(jsonPath("$.total.donVi").value("VND"));
    }

    @Test
    void ban1BaoSapBiBoBan2ThiKhong() throws Exception {
        mockMvc.perform(get("/orders/3"))
                .andExpect(header().exists("Deprecation"))
                .andExpect(header().exists("Sunset"))
                .andExpect(header().exists("Link"));
        mockMvc.perform(get("/orders/3").header("API-Version", "2.0"))
                .andExpect(header().doesNotExist("Deprecation"));
    }

    @Test
    void banKhongCoThiBao400() throws Exception {
        for (String v : new String[] {"3.0", "1.5", "abc"}) {
            mockMvc.perform(get("/orders/3").header("API-Version", v)).andExpect(status().isBadRequest());
        }
    }

    // Vì sao không đổi thẳng OrderResponse: client cũ đọc total thành số, gặp một object là hỏng.
    @Test
    void clientCuDocDuocBan1NhungHongVoiBan2() throws Exception {
        JsonMapper mapper = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
        String ban1 = mockMvc.perform(get("/orders/3")).andReturn().getResponse().getContentAsString();
        String ban2 = mockMvc.perform(get("/orders/3").header("API-Version", "2.0")).andReturn().getResponse().getContentAsString();

        assertThat(mapper.readValue(ban1, OrderCu.class).total()).isEqualTo(170000);
        assertThatThrownBy(() -> mapper.readValue(ban2, OrderCu.class))
                .satisfies(e -> System.out.println("CLIENT CU HONG: " + e.getMessage().lines().findFirst().orElse("")));
    }
}
