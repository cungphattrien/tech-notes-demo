package vn.moc.orderapi.baomat;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

// Ai được gọi gì, và kiểm "ai đang gọi" bằng cách nào.
// @EnableMethodSecurity: bật @PreAuthorize trên method (chạy qua proxy, như @Transactional).
@Configuration
@EnableMethodSecurity
public class BaoMatConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(quyen -> quyen
                .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh", "/auth/logout").permitAll()
                .requestMatchers(HttpMethod.GET, "/menu", "/menu/*").permitAll() // khách xem thực đơn không cần đăng nhập
                .requestMatchers("/menu", "/menu/*").hasRole("QUAN_LY")          // thêm, sửa, xóa món: chỉ quản lý
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/error").permitAll()                           // để lỗi vẫn trả được ProblemDetail
                .anyRequest().authenticated())                                   // mọi thứ khác: phải có token hợp lệ
            // API không dùng cookie mà dùng header Authorization: Bearer <token>, nên không cần CSRF token
            // và không cần session trên server (xem bài filter chain, CORS và CSRF).
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Đọc header Authorization: Bearer ..., kiểm chữ ký và hạn của JWT bằng JwtDecoder bên dưới.
            .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults()));
        return http.build();
    }

    // Mặc định Spring đọc quyền từ claim "scope" (thành "SCOPE_..."), không biết tới claim "roles" của mình.
    // Thiếu bean này, token có "roles": ["QUAN_LY"] vẫn bị 403 ở mọi chỗ hasRole("QUAN_LY").
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter quyen = new JwtGrantedAuthoritiesConverter();
        quyen.setAuthoritiesClaimName("roles");
        quyen.setAuthorityPrefix("ROLE_");                 // "QUAN_LY" -> "ROLE_QUAN_LY", đúng thứ hasRole cần
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(quyen);
        return converter;
    }

    // "{bcrypt}$2a$10$...": tiền tố cho biết thuật toán, nên về sau đổi thuật toán mà mật khẩu cũ vẫn kiểm được.
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // Dùng cho POST /auth/login: tải tài khoản qua TaiKhoanService, so mật khẩu bằng PasswordEncoder.
    @Bean
    AuthenticationManager authenticationManager(TaiKhoanService taiKhoan, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(taiKhoan);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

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
