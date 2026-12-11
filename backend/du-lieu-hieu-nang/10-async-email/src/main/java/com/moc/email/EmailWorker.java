package com.moc.email;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Takes jobs from the queue. If it throws, Spring retries as configured; when the attempts run out the message goes to the dead queue. */
@Component
class EmailWorker {

    private final EmailSender emailSender;

    EmailWorker(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    @RabbitListener(queues = QueueConfig.QUEUE)
    void receive(String content) {
        String[] p = content.split(";", 2);
        emailSender.send(p[0], p[1]);
    }
}
