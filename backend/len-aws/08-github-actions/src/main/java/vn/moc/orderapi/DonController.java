package vn.moc.orderapi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
class DonController {

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Tính số tiền phải trả cho một đơn có tổng tạm tính cho trước. */
    @GetMapping("/tinh-tien")
    Map<String, Long> tinhTien(@RequestParam long tongTam) {
        return Map.of("tongTam", tongTam, "phaiTra", TinhTien.tinh(tongTam));
    }
}
