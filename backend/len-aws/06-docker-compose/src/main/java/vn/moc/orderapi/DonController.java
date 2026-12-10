package vn.moc.orderapi;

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
class DonController {

    private final JdbcClient jdbc;
    private final StringRedisTemplate redis;

    DonController(JdbcClient jdbc, StringRedisTemplate redis) {
        this.jdbc = jdbc;
        this.redis = redis;
    }

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Ứng dụng có nói chuyện được với PostgreSQL và Redis không, và đang chạy trên máy nào. */
    @GetMapping("/thong-tin")
    Map<String, String> thongTin() throws UnknownHostException {
        String postgres = jdbc.sql("SELECT split_part(version(), ' ', 2)").query(String.class).single();
        String pingRedis = redis.execute((org.springframework.data.redis.core.RedisCallback<String>) RedisConnection::ping);
        return Map.of(
                "may", InetAddress.getLocalHost().getHostName(),
                "postgres", postgres,
                "redis", pingRedis == null ? "không trả lời" : pingRedis);
    }

    /** Ghi một đơn vào PostgreSQL, trả về mã đơn. */
    @PostMapping("/don")
    Map<String, Object> taoDon(@RequestBody Map<String, String> don) {
        Long id = jdbc.sql("INSERT INTO don_hang (khach, mon) VALUES (:khach, :mon) RETURNING id")
                .param("khach", don.get("khach"))
                .param("mon", don.get("mon"))
                .query(Long.class).single();
        return Map.of("id", id);
    }

    @GetMapping("/don")
    Map<String, Object> demDon() {
        Long so = jdbc.sql("SELECT count(*) FROM don_hang").query(Long.class).single();
        return Map.of("soDon", so);
    }

    /** Đếm lượt xem bằng INCR của Redis. */
    @GetMapping("/luot-xem")
    Map<String, Object> luotXem() {
        return Map.of("luotXem", redis.opsForValue().increment("luot-xem"));
    }
}
