package com.moc.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sends the confirmation email over SMTP (Mailpit). Two things are simulated for the experiments:
 * - a slow email server: every send takes an extra 2 seconds;
 * - failures: an address containing "fail" always fails, an address containing "retry" fails the first two times and then works.
 */
@Service
class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);
    private final JavaMailSender mailSender;
    private final Map<String, AtomicInteger> attempts = new ConcurrentHashMap<>();

    EmailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    void send(String to, String item) {
        int attempt = attempts.computeIfAbsent(to, k -> new AtomicInteger()).incrementAndGet();
        try {
            Thread.sleep(2000);   // simulate a slow email server
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (to.contains("fail") || (to.contains("retry") && attempt <= 2)) {
            log.info("send failed, attempt {} for {}", attempt, to);
            throw new IllegalStateException("the email server refused (attempt " + attempt + ") for " + to);
        }
        SimpleMailMessage m = new SimpleMailMessage();
        m.setFrom("shop@moc.vn");
        m.setTo(to);
        m.setSubject("Moc shop: we received your order " + item);
        m.setText("Thank you, the shop received your order " + item + ".");
        mailSender.send(m);
        log.info("email sent to {} (attempt {})", to, attempt);
    }
}
