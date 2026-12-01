package vn.moc.orderapi.email;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.Order;
import vn.moc.orderapi.OrderRepository;
import vn.moc.orderapi.loi.KhongTimThayException;

// Gửi email xác nhận đơn: GIẢ LẬP (demo không gửi email thật). Đọc đơn từ database để soạn nội dung,
// rồi "gửi" mất moc.email.do-tre (mặc định 2 giây), như một máy chủ email chậm.
@Service
public class EmailXacNhan {

    private static final Logger log = LoggerFactory.getLogger(EmailXacNhan.class);

    private final OrderRepository orders;
    private final Duration doTre;
    // Mã các đơn đã gửi email: cho test kiểm tra. CopyOnWriteArrayList: an toàn khi nhiều luồng cùng thêm.
    private final List<Long> daGui = new CopyOnWriteArrayList<>();

    public EmailXacNhan(OrderRepository orders, @Value("${moc.email.do-tre:2s}") Duration doTre) {
        this.orders = orders;
        this.doTre = doTre;
    }

    @Transactional(readOnly = true)
    public void guiXacNhan(long orderId) {
        Order don = orders.timDayDu(orderId).orElseThrow(() -> new KhongTimThayException("đơn", orderId));
        String noiDung = "Quán Mộc đã nhận đơn " + orderId + " của " + don.getCustomerName() + ": " + don.getTotal() + " đồng";
        try {
            Thread.sleep(doTre);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        daGui.add(orderId);
        log.info("Đã gửi email: {}", noiDung);
    }

    public List<Long> daGui() {
        return List.copyOf(daGui);
    }
}
