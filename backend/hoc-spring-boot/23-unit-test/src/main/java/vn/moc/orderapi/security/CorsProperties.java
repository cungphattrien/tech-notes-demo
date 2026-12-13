package vn.moc.orderapi.security;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

// moc.cors.allowed-origins: the web pages (scheme + domain + port) allowed to call this API from a browser.
@ConfigurationProperties(prefix = "moc.cors")
public record CorsProperties(List<String> allowedOrigins) {
}
