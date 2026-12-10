package vn.moc.gioihan;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
class MonController {

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Endpoint bị giới hạn tốc độ (đường dẫn bắt đầu bằng /api/). */
    @GetMapping("/api/mon")
    List<Map<String, Object>> danhSachMon() {
        return List.of(
                Map.of("ten", "Cà phê sữa", "gia", 35000),
                Map.of("ten", "Bạc xỉu", "gia", 39000),
                Map.of("ten", "Trà đào", "gia", 45000));
    }
}
