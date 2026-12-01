package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// ETag của GET /orders/{id}: đơn không đổi thì 304 và chỉ tốn một câu SQL một cột; đơn đổi thì ETag đổi.
@Transactional
@WithMockUser(username = "thu-ngan")
class EtagTest extends KiemThuTichHop {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EntityManager em;

    @Autowired
    EntityManagerFactory emf;

    String layEtag(String phienBan) throws Exception {
        var req = get("/orders/3");
        if (phienBan != null) {
            req.header("API-Version", phienBan);
        }
        return mockMvc.perform(req).andExpect(status().isOk()).andReturn().getResponse().getHeader(HttpHeaders.ETAG);
    }

    @Test
    void donKhongDoiThiTra304ChiMotCauSql() throws Exception {
        String etag = layEtag(null);
        assertThat(etag).isNotBlank();

        Statistics thongKe = emf.unwrap(SessionFactory.class).getStatistics();
        thongKe.clear();
        var kq = mockMvc.perform(get("/orders/3").header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified())
                .andReturn().getResponse();
        assertThat(kq.getContentAsString()).isEmpty();
        assertThat(thongKe.getPrepareStatementCount()).isEqualTo(1);   // chỉ select updated_at
    }

    @Test
    void donDoiThiEtagDoiVaTraLaiDayDu() throws Exception {
        String etagCu = layEtag(null);
        mockMvc.perform(patch("/orders/3/lines/4").contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":5}"))
                .andExpect(status().isOk());
        em.flush();

        mockMvc.perform(get("/orders/3").header(HttpHeaders.IF_NONE_MATCH, etagCu))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, org.hamcrest.Matchers.not(etagCu)));
    }

    @Test
    void etagCuaHaiPhienBanKhacNhau() throws Exception {
        String ban1 = layEtag(null);
        String ban2 = layEtag("2.0");
        assertThat(ban1).isNotEqualTo(ban2);
        // gửi ETag của bản 1 khi xin bản 2: không được trả 304, vì nội dung khác
        mockMvc.perform(get("/orders/3").header("API-Version", "2.0").header(HttpHeaders.IF_NONE_MATCH, ban1))
                .andExpect(status().isOk());
    }
}
