package vn.moc.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Gửi email xác nhận qua SMTP (Mailpit). Có hai chỗ giả lập để thí nghiệm:
 * - máy chủ email chậm: mỗi lần gửi mất thêm 2 giây;
 * - lỗi: địa chỉ có "loi" luôn lỗi, địa chỉ có "thu-lai" lỗi hai lần đầu rồi gửi được.
 */
@Service
class GuiEmail {

    private static final Logger log = LoggerFactory.getLogger(GuiEmail.class);
    private final JavaMailSender mailSender;
    private final Map<String, AtomicInteger> soLan = new ConcurrentHashMap<>();

    GuiEmail(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    void gui(String den, String mon) {
        int lan = soLan.computeIfAbsent(den, k -> new AtomicInteger()).incrementAndGet();
        try {
            Thread.sleep(2000);   // giả lập máy chủ email chậm
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (den.contains("loi") || (den.contains("thu-lai") && lan <= 2)) {
            log.info("gửi thất bại lần {} cho {}", lan, den);
            throw new IllegalStateException("máy chủ email từ chối (lần " + lan + ") cho " + den);
        }
        SimpleMailMessage m = new SimpleMailMessage();
        m.setFrom("quan@moc.vn");
        m.setTo(den);
        m.setSubject("Quán Mộc: đã nhận đơn " + mon);
        m.setText("Cảm ơn bạn, quán đã nhận đơn " + mon + ".");
        mailSender.send(m);
        log.info("đã gửi email tới {} (lần thử {})", den, lan);
    }
}
