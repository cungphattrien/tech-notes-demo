package com.moc.orderapi;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** A tiny order-api: every call to GET /orders/next takes the next order number from Redis, so the app really depends on Redis. */
@SpringBootApplication
@RestController
public class OrderApiApplication {

    private static final Logger log = LoggerFactory.getLogger(OrderApiApplication.class);

    private final StringRedisTemplate redis;
    private final Counter created;

    public OrderApiApplication(StringRedisTemplate redis, MeterRegistry registry) {
        this.redis = redis;
        this.created = Counter.builder("moc.orders.created").description("Orders created").register(registry);
    }

    @GetMapping("/orders/next")
    String next() {
        Long number = redis.opsForValue().increment("order:number");   // fails with an exception when Redis is down
        created.increment();
        log.info("created order {}", number);
        return "order " + number + "\n";
    }

    public static void main(String[] args) {
        SpringApplication.run(OrderApiApplication.class, args);
    }
}
