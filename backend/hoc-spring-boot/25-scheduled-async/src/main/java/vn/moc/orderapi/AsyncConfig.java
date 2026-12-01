package vn.moc.orderapi;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// Bật @Async: method có @Async chạy trên một luồng khác (nhóm luồng "task-" do Spring Boot tạo sẵn),
// người gọi không phải chờ. Chạy qua proxy, như @Transactional: gọi từ chính class đó thì không async.
@Configuration
@EnableAsync
public class AsyncConfig {
}
