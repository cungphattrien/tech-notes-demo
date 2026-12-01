package vn.moc.orderapi.giaohang;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

// moc.giao-hang.*: địa chỉ dịch vụ giao hàng và các giới hạn thời gian khi gọi nó.
// connectTimeout: chờ mở kết nối tối đa bao lâu. readTimeout: đã kết nối, chờ câu trả lời tối đa bao lâu.
@ConfigurationProperties(prefix = "moc.giao-hang")
public record GiaoHangProperties(String url, Duration connectTimeout, Duration readTimeout) {
}
