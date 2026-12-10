package vn.moc.orderapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Bản rút gọn của order-api: lưu đơn vào PostgreSQL và đếm lượt xem bằng Redis, để tập này tập trung vào Docker Compose. */
@SpringBootApplication
public class OrderApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderApiApplication.class, args);
    }
}
