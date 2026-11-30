package vn.moc.orderapi.baomat;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

// moc.jwt.* trong application.yml. secret: khóa bí mật dạng Base64, ít nhất 32 byte (256 bit) cho HS256.
// thoiHan: hạn của access token (JWT). refreshThoiHan: hạn của refresh token (lưu trong database).
@ConfigurationProperties(prefix = "moc.jwt")
public record JwtProperties(String secret, Duration thoiHan, String issuer, Duration refreshThoiHan) {
}
