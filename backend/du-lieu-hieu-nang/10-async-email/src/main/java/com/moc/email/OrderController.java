package com.moc.email;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
class OrderController {

    private final EmailSender emailSender;
    private final RabbitTemplate rabbit;

    OrderController(EmailSender emailSender, RabbitTemplate rabbit) {
        this.emailSender = emailSender;
        this.rabbit = rabbit;
    }

    /** Way 1: send the email inside the request. The customer waits until the email is sent before getting an answer. */
    @PostMapping("/api/orders/sync")
    ResponseEntity<Map<String, String>> syncOrder(@RequestParam String email, @RequestParam String item) {
        emailSender.send(email, item);
        return ResponseEntity.ok(Map.of("status", "ordered-and-email-sent"));
    }

    /** Way 2: once the order is placed, put the email job in the queue and answer right away (202 Accepted). */
    @PostMapping("/api/orders/async")
    ResponseEntity<Map<String, String>> asyncOrder(@RequestParam String email, @RequestParam String item) {
        rabbit.convertAndSend("email", QueueConfig.QUEUE, email + ";" + item);
        return ResponseEntity.accepted().body(Map.of("status", "ordered-email-will-be-sent-later"));
    }
}
