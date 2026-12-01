package vn.moc.orderapi.lich;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.NhatKyService;
import vn.moc.orderapi.Order;
import vn.moc.orderapi.OrderEventRepository;
import vn.moc.orderapi.OrderRepository;
import vn.moc.orderapi.OrderStatus;

// Mỗi phút: tìm đơn mới (chưa trả tiền) đã chờ quá 15 phút, ghi nhật ký "NHAC_CHO" và một dòng log WARN cho quầy.
// Chỉ xét đơn tạo trong 2 giờ gần đây, và mỗi đơn chỉ nhắc một lần.
@Component
public class NhacDonJob {

    private static final Logger log = LoggerFactory.getLogger(NhacDonJob.class);

    private final OrderRepository orders;
    private final OrderEventRepository events;
    private final NhatKyService nhatKy;
    private final Clock dongHo;
    private final Duration choToiDa;

    public NhacDonJob(OrderRepository orders, OrderEventRepository events, NhatKyService nhatKy, Clock dongHo,
                      @Value("${moc.nhac-don.cho-toi-da:15m}") Duration choToiDa) {
        this.orders = orders;
        this.events = events;
        this.nhatKy = nhatKy;
        this.dongHo = dongHo;
        this.choToiDa = choToiDa;
    }

    // fixedDelay: lần sau bắt đầu 1 phút SAU KHI lần trước xong (không chồng lên nhau nếu một lần chạy lâu).
    // initialDelay: chờ 10 giây sau khi ứng dụng khởi động rồi mới chạy lần đầu.
    @Scheduled(fixedDelayString = "${moc.nhac-don.chu-ky:1m}", initialDelayString = "10s")
    @Transactional
    public int nhac() {
        // created_at của đơn là LocalDateTime theo múi giờ của máy chạy order-api (bài auditing),
        // nên mốc so sánh cũng phải tính theo múi giờ đó. Xem bài java.time của series Java về cái giá của LocalDateTime.
        LocalDateTime bayGio = LocalDateTime.now(dongHo.withZone(ZoneId.systemDefault()));
        List<Order> choLau = orders.findByStatusAndCreatedAtBetween(OrderStatus.NEW,
                bayGio.minusHours(2), bayGio.minus(choToiDa));
        int soNhac = 0;
        for (Order don : choLau) {
            if (events.existsByOrderIdAndType(don.getId(), "NHAC_CHO")) {
                continue;
            }
            long phut = Duration.between(don.getCreatedAt(), bayGio).toMinutes();
            nhatKy.ghi(don.getId(), "NHAC_CHO", "Đã chờ " + phut + " phút");
            log.warn("Đơn {} của {} đã chờ {} phút", don.getId(), don.getCustomerName(), phut);
            soNhac++;
        }
        log.info("Nhắc đơn: {} đơn mới phải nhắc", soNhac);
        return soNhac;
    }
}
