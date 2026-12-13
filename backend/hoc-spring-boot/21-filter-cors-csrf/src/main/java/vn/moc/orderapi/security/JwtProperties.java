package vn.moc.orderapi.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

// moc.jwt.* in application.yml. secret: a Base64 secret key, at least 32 bytes (256 bits) for HS256.
// expiry: lifetime of the access token (JWT). refreshExpiry: lifetime of the refresh token (stored in the database).
@ConfigurationProperties(prefix = "moc.jwt")
public record JwtProperties(String secret, Duration expiry, String issuer, Duration refreshExpiry) {
}
