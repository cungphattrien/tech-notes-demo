package vn.moc.orderapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

@RestController
class ThongTinController {

    /** Tên quán đọc từ biến môi trường MOC_TEN_QUAN (Spring tự ghép với moc.ten-quan); không đặt thì dùng "Mộc". */
    @Value("${moc.ten-quan:Mộc}")
    private String tenQuan;

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Cho biết ứng dụng đang chạy trên máy nào, bằng Java nào: trong container, "may" là mã container. */
    @GetMapping("/thong-tin")
    Map<String, String> thongTin() throws UnknownHostException {
        return Map.of(
                "quan", tenQuan,
                "may", InetAddress.getLocalHost().getHostName(),
                "java", System.getProperty("java.version"));
    }

    @GetMapping("/don/{id}")
    Map<String, Object> don(@org.springframework.web.bind.annotation.PathVariable long id) {
        return Map.of("id", id, "khach", "Minh", "mon", "Cà phê sữa", "soLuong", 2);
    }
}
