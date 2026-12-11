package com.moc.orderapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** A trimmed-down order-api: saves orders in PostgreSQL and counts page views with Redis, so this part can focus on Docker Compose. */
@SpringBootApplication
public class OrderApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderApiApplication.class, args);
    }
}
