package vn.moc.orderapi.lich;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// Bật các việc chạy theo lịch (@Scheduled). Tắt được bằng moc.lich.bat=false: test tích hợp tắt nó, để không có
// việc nền nào tự chạy giữa chừng và sửa dữ liệu mà test đang kiểm (test gọi thẳng method của job khi cần).
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "moc.lich.bat", havingValue = "true", matchIfMissing = true)
public class LichConfig {
}
