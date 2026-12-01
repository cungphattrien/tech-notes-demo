package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.net.SocketTimeoutException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import vn.moc.orderapi.giaohang.ChuyenGiao;
import vn.moc.orderapi.giaohang.DichVuGiaoHang;
import vn.moc.orderapi.giaohang.GiaoHangLoiException;

// Test DichVuGiaoHang với dịch vụ giao hàng GIẢ do MockRestServiceServer dựng: không mạng, không Docker, không cổng 9090.
// Cần một Spring context nhỏ (không phải @SpringBootTest) vì @Retryable chạy qua proxy: new DichVuGiaoHang(...) thì không có thử lại.
@SpringJUnitConfig(DichVuGiaoHangTest.CauHinh.class)
class DichVuGiaoHangTest {

    private static final String URL = "http://giao-hang.test/chuyen";
    private static final String CHUYEN_C1 = "{\"maChuyen\":\"C-1\",\"phiShip\":18000}";

    @Configuration
    @EnableResilientMethods
    static class CauHinh {

        @Bean
        RestClient.Builder builder() {
            return RestClient.builder();
        }

        // Gắn một dịch vụ giả vào builder TRƯỚC khi build RestClient: mọi request của RestClient đi vào đó.
        @Bean
        MockRestServiceServer dichVuGia(RestClient.Builder builder) {
            return MockRestServiceServer.bindTo(builder).build();
        }

        @Bean
        RestClient restClientGiaoHang(RestClient.Builder builder, MockRestServiceServer dichVuGia) {
            // tham số dichVuGia chỉ để bảo đảm nó được tạo (và gắn vào builder) trước khi build
            return builder.baseUrl("http://giao-hang.test").build();
        }

        @Bean
        DichVuGiaoHang dichVuGiaoHang(RestClient restClientGiaoHang) {
            return new DichVuGiaoHang(restClientGiaoHang);
        }
    }

    @Autowired
    DichVuGiaoHang giaoHang;

    @Autowired
    MockRestServiceServer dichVuGia;

    // MockRestServiceServer nhớ các mong đợi của test trước: đặt lại trước mỗi test.
    @org.junit.jupiter.api.BeforeEach
    void datLai() {
        dichVuGia.reset();
    }

    @Test
    void thanhCongLanDauGuiKhoaIdempotency() {
        dichVuGia.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Idempotency-Key", "don-3"))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(CHUYEN_C1));

        ChuyenGiao chuyen = giaoHang.taoChuyen(3, "12 Lý Thường Kiệt");

        assertThat(chuyen).isEqualTo(new ChuyenGiao("C-1", 18_000));
        dichVuGia.verify();
    }

    @Test
    void loi503HaiLanRoiThanhCongThiThuLaiDuoc() {
        dichVuGia.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        dichVuGia.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        dichVuGia.expect(requestTo(URL))
                .andRespond(withSuccess(CHUYEN_C1, MediaType.APPLICATION_JSON));

        ChuyenGiao chuyen = giaoHang.taoChuyen(3, "12 Lý Thường Kiệt");

        assertThat(chuyen.maChuyen()).isEqualTo("C-1");
        dichVuGia.verify();                          // đúng 3 lần gọi: 1 lần đầu và 2 lần thử lại
    }

    @Test
    void ba503LienTiepThiBoCuocVaChiGoiBaLan() {
        for (int i = 0; i < 3; i++) {
            dichVuGia.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        }

        assertThatThrownBy(() -> giaoHang.taoChuyen(3, "12 Lý Thường Kiệt"))
                .isInstanceOf(GiaoHangLoiException.class)
                .hasMessageContaining("503");

        dichVuGia.verify();                          // không có lần gọi thứ tư
    }

    @Test
    void loi400KhongThuLaiVaGuiLaiVanSai() {
        dichVuGia.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThatThrownBy(() -> giaoHang.taoChuyen(3, ""))
                .isInstanceOf(HttpClientErrorException.BadRequest.class);

        dichVuGia.verify();                          // chỉ 1 lần gọi: lần thứ hai sẽ làm test đỏ ("No further requests expected")
    }

    @Test
    void timeoutThiThuLaRoiBaoLoiMang() throws IOException {
        for (int i = 0; i < 3; i++) {
            dichVuGia.expect(requestTo(URL)).andRespond(withException(new SocketTimeoutException("Read timed out")));
        }

        assertThatThrownBy(() -> giaoHang.taoChuyen(3, "12 Lý Thường Kiệt"))
                .isInstanceOf(ResourceAccessException.class)
                .hasMessageContaining("Read timed out");

        dichVuGia.verify();
    }
}
