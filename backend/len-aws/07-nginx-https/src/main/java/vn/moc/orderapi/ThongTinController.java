package vn.moc.orderapi;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
class ThongTinController {

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Ứng dụng thấy request này đến bằng giao thức gì, từ địa chỉ nào, và nginx đã gửi kèm những header nào. */
    @GetMapping("/ai-goi")
    Map<String, String> aiGoi(HttpServletRequest request) {
        Map<String, String> kq = new LinkedHashMap<>();
        kq.put("giaoThuc", request.getScheme());
        kq.put("diaChiNguoiGoi", request.getRemoteAddr());
        kq.put("host", request.getHeader("Host"));
        kq.put("xForwardedFor", request.getHeader("X-Forwarded-For"));
        kq.put("xForwardedProto", request.getHeader("X-Forwarded-Proto"));
        return kq;
    }

    /** Chờ một số giây rồi mới trả lời, để thử nginx ngắt kết nối khi ứng dụng phía sau quá chậm. */
    @GetMapping("/cham")
    String cham(@RequestParam int giay) throws InterruptedException {
        Thread.sleep(giay * 1000L);
        return "xong sau " + giay + " giây";
    }
}
