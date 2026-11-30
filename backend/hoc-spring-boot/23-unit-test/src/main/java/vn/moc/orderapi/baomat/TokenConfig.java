package vn.moc.orderapi.baomat;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

// Ký và kiểm JWT (HS256) bằng khóa moc.jwt.secret. Tách khỏi BaoMatConfig (xem bài unit test).
@Configuration
public class TokenConfig {

    // HS256: cùng một khóa bí mật để ký (JwtEncoder) và để kiểm (JwtDecoder). Chỉ order-api giữ khóa này.
    @Bean
    SecretKey khoaKy(JwtProperties jwt) {
        byte[] khoa = Base64.getDecoder().decode(jwt.secret());
        if (khoa.length < 32) {
            throw new IllegalStateException("moc.jwt.secret phải dài ít nhất 32 byte cho HS256, đang có " + khoa.length);
        }
        return new SecretKeySpec(khoa, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey khoaKy) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(khoaKy));
    }

    // Kiểm chữ ký, rồi kiểm hạn và người phát hành. Mặc định Spring cho lệch đồng hồ 60 giây, tức token
    // hết hạn vẫn dùng được thêm tới một phút. Ở đây chỉ order-api vừa ký vừa kiểm (cùng một đồng hồ),
    // nên 5 giây là đủ.
    @Bean
    JwtDecoder jwtDecoder(SecretKey khoaKy, JwtProperties jwt) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(khoaKy).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(Duration.ofSeconds(5)),
                new JwtIssuerValidator(jwt.issuer())));
        return decoder;
    }

    // Đồng hồ hệ thống; test thay bằng đồng hồ cố định để tạo token đã hết hạn.
    @Bean
    Clock dongHo() {
        return Clock.systemUTC();
    }
}
