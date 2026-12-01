package vn.moc.orderapi.giaohang;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

// Gọi dịch vụ giao hàng bên ngoài để tạo chuyến cho một đơn.
@Service
public class DichVuGiaoHang {

    private static final Logger log = LoggerFactory.getLogger(DichVuGiaoHang.class);

    // Thân request gửi đi.
    record YeuCauChuyen(long orderId, String diaChi) {
    }

    private final RestClient restClient;

    public DichVuGiaoHang(RestClient restClientGiaoHang) {
        this.restClient = restClientGiaoHang;
    }

    // Thử lại tối đa 2 lần (tổng 3 lần gọi) khi lỗi TẠM THỜI: 5xx hoặc lỗi mạng, timeout (ResourceAccessException).
    // Lần thử lại thứ nhất chờ 300 ms, lần thứ hai chờ 600 ms (multiplier 2), để dịch vụ kịp hồi lại.
    // Lỗi 4xx (dữ liệu sai) không thử lại: gửi lại y hệt thì vẫn sai.
    // Idempotency-Key: cùng một đơn luôn gửi cùng một khóa. Nếu lần trước đã tạo chuyến nhưng câu trả lời bị mất
    // (timeout), dịch vụ thấy khóa cũ và trả lại chuyến cũ thay vì tạo chuyến thứ hai.
    @Retryable(includes = {GiaoHangLoiException.class, ResourceAccessException.class},
            maxRetries = 2, delay = 300, multiplier = 2)
    public ChuyenGiao taoChuyen(long orderId, String diaChi) {
        log.info("Gọi dịch vụ giao hàng cho đơn {}", orderId);
        return restClient.post()
                .uri("/chuyen")
                .header("Idempotency-Key", "don-" + orderId)
                .body(new YeuCauChuyen(orderId, diaChi))
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    throw new GiaoHangLoiException("Dịch vụ giao hàng trả " + response.getStatusCode().value());
                })
                .body(ChuyenGiao.class);
    }
}
