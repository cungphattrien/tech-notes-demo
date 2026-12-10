package vn.moc.email;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
class DonController {

    private final GuiEmail guiEmail;
    private final RabbitTemplate rabbit;

    DonController(GuiEmail guiEmail, RabbitTemplate rabbit) {
        this.guiEmail = guiEmail;
        this.rabbit = rabbit;
    }

    /** Cách 1: gửi email ngay trong request. Khách phải đợi email gửi xong mới nhận được câu trả lời. */
    @PostMapping("/api/don/dong-bo")
    ResponseEntity<Map<String, String>> dongBo(@RequestParam String email, @RequestParam String mon) {
        guiEmail.gui(email, mon);
        return ResponseEntity.ok(Map.of("trangThai", "da-dat-va-da-gui-email"));
    }

    /** Cách 2: đặt đơn xong thì bỏ việc gửi email vào hàng đợi rồi trả lời ngay (202 Accepted). */
    @PostMapping("/api/don/bat-dong-bo")
    ResponseEntity<Map<String, String>> batDongBo(@RequestParam String email, @RequestParam String mon) {
        rabbit.convertAndSend("email", CauHinhHangDoi.HANG_DOI, email + ";" + mon);
        return ResponseEntity.accepted().body(Map.of("trangThai", "da-dat-email-se-gui-sau"));
    }
}
