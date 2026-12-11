package com.moc.orderapi;

import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

@RestController
class OrderController {

    private final JdbcClient jdbc;
    private final StringRedisTemplate redis;

    OrderController(JdbcClient jdbc, StringRedisTemplate redis) {
        this.jdbc = jdbc;
        this.redis = redis;
    }

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Can the application talk to PostgreSQL and Redis, and on which machine does it run. */
    @GetMapping("/info")
    Map<String, String> info() throws UnknownHostException {
        String postgres = jdbc.sql("SELECT split_part(version(), ' ', 2)").query(String.class).single();
        String pingRedis = redis.execute((org.springframework.data.redis.core.RedisCallback<String>) RedisConnection::ping);
        return Map.of(
                "host", InetAddress.getLocalHost().getHostName(),
                "postgres", postgres,
                "redis", pingRedis == null ? "no answer" : pingRedis);
    }

    /** Writes an order into PostgreSQL, returns the order id. */
    @PostMapping("/orders")
    Map<String, Object> createOrder(@RequestBody Map<String, String> order) {
        Long id = jdbc.sql("INSERT INTO orders (customer, item) VALUES (:customer, :item) RETURNING id")
                .param("customer", order.get("customer"))
                .param("item", order.get("item"))
                .query(Long.class).single();
        return Map.of("id", id);
    }

    @GetMapping("/orders")
    Map<String, Object> countOrders() {
        Long count = jdbc.sql("SELECT count(*) FROM orders").query(Long.class).single();
        return Map.of("orderCount", count);
    }

    /** Counts page views with the INCR of Redis. */
    @GetMapping("/page-views")
    Map<String, Object> pageViews() {
        return Map.of("pageViews", redis.opsForValue().increment("page-views"));
    }
}
