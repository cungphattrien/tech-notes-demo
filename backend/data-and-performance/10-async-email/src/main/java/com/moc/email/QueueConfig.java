package com.moc.email;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** The queue of email jobs, and the "dead letter" queue that receives the messages whose processing failed every attempt. */
@Configuration
class QueueConfig {

    static final String QUEUE = "email.send";
    static final String DEAD_QUEUE = "email.send.dead";

    @Bean
    DirectExchange sendExchange() {
        return new DirectExchange("email");
    }

    @Bean
    DirectExchange deadExchange() {
        return new DirectExchange("email.dead");
    }

    @Bean
    Queue sendQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange("email.dead")          // rejected messages are moved here
                .deadLetterRoutingKey(DEAD_QUEUE)
                .build();
    }

    @Bean
    Queue deadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE).build();
    }

    @Bean
    Binding sendBinding() {
        return BindingBuilder.bind(sendQueue()).to(sendExchange()).with(QUEUE);
    }

    @Bean
    Binding deadBinding() {
        return BindingBuilder.bind(deadQueue()).to(deadExchange()).with(DEAD_QUEUE);
    }
}
