package vn.moc.orderapi.baomat;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

// moc.cors.allowed-origins: các trang web (scheme + tên miền + cổng) được gọi API này từ trình duyệt.
@ConfigurationProperties(prefix = "moc.cors")
public record CorsProperties(List<String> allowedOrigins) {
}
