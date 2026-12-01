package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vn.moc.orderapi.baomat.BaoMatConfig;
import vn.moc.orderapi.baomat.BaoMatLoiHandler;
import vn.moc.orderapi.dto.OrderLineResponse;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.loi.KhongTimThayException;

// Test lát cắt: chỉ dựng phần web (OrderController, XuLyLoiToanCuc, filter, Jackson, Spring Security),
// không JPA, không database, không Docker. Service là mock (@MockitoBean): mỗi test tự nói service trả gì.
// @Import: BaoMatConfig là @Configuration, @WebMvcTest không tự quét nó; thiếu dòng này, test chạy với
// cấu hình bảo mật mặc định của Spring Boot (HTTP Basic), không phải cấu hình thật của order-api.
@WebMvcTest(OrderController.class)
@Import({BaoMatConfig.class, BaoMatLoiHandler.class})
class OrderControllerWebTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    OrderService service;

    @MockitoBean
    NhatKyService nhatKy;

    // Chuỗi filter cần một JwtDecoder để dựng; test dùng jwt() nên decoder không bao giờ được gọi.
    @MockitoBean
    JwtDecoder jwtDecoder;

    static OrderResponse donMau() {
        return new OrderResponse(7, "Lan", OrderStatus.NEW, LocalDateTime.of(2026, 12, 12, 8, 0), "thu-ngan",
                LocalDateTime.of(2026, 12, 12, 8, 0), "thu-ngan",
                List.of(new OrderLineResponse(11, 3, "Trà đào", 2, 45_000, 90_000)), 90_000);
    }

    @Test
    void khongTokenThi401CoProblemDetail() throws Exception {
        mockMvc.perform(get("/orders/7"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Bearer")))
                .andExpect(jsonPath("$.title").value("Cần đăng nhập"));

        verify(service, never()).xemDon(7L);
    }

    @Test
    void xemDonTraJsonTuService() throws Exception {
        when(service.thoiDiemSua(7L)).thenReturn(LocalDateTime.of(2026, 12, 12, 8, 0));   // controller lấy ETag trước
        when(service.xemDon(7L)).thenReturn(donMau());

        mockMvc.perform(get("/orders/7").with(jwt().jwt(t -> t.subject("thu-ngan"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Lan"))
                .andExpect(jsonPath("$.lines[0].name").value("Trà đào"))
                .andExpect(jsonPath("$.total").value(90_000));
    }

    @Test
    void donKhongCoThi404CoProblemDetail() throws Exception {
        when(service.thoiDiemSua(99L)).thenThrow(new KhongTimThayException("đơn", 99));   // 404 giờ phát sinh ở bước lấy ETag

        mockMvc.perform(get("/orders/99").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Không tìm thấy đơn mã 99"));
    }

    @Test
    void datMonKhongCoMonThi400VaKhongGoiService() throws Exception {
        mockMvc.perform(post("/orders").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Lan\",\"lines\":[]}"))
                .andExpect(status().isBadRequest());

        verify(service, never()).datMon(anyString(), anyList());
    }

    @Test
    void thamSoTimKiemDuocGomDungVaoDonTimKiem() throws Exception {
        when(service.timDon(any(), any())).thenReturn(new PageImpl<>(List.of(donMau())));

        mockMvc.perform(get("/orders").with(jwt())
                        .param("khach", "Lan")
                        .param("trangThai", "PAID", "DONE")
                        .param("tu", "2026-12-12T00:00")
                        .param("mon", "1", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(7));

        ArgumentCaptor<DonTimKiem> tim = ArgumentCaptor.forClass(DonTimKiem.class);
        ArgumentCaptor<Pageable> trang = ArgumentCaptor.forClass(Pageable.class);
        verify(service).timDon(tim.capture(), trang.capture());
        assertThat(tim.getValue().khach()).isEqualTo("Lan");
        assertThat(tim.getValue().trangThai()).containsExactly(OrderStatus.PAID, OrderStatus.DONE);
        assertThat(tim.getValue().tu()).isEqualTo(LocalDateTime.of(2026, 12, 12, 0, 0));
        assertThat(tim.getValue().den()).isNull();
        assertThat(tim.getValue().mon()).containsExactly(1L, 3L);
        assertThat(trang.getValue().getPageSize()).isEqualTo(20);               // mặc định của @PageableDefault
        assertThat(trang.getValue().getSort().toString()).isEqualTo("id: DESC");
    }

    @Test
    void ngaySaiDinhDangThi400NeuRoTenTruong() throws Exception {
        mockMvc.perform(get("/orders").with(jwt()).param("tu", "12/12/2026"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("tu"));

        verify(service, never()).timDon(any(), any());
    }
}
