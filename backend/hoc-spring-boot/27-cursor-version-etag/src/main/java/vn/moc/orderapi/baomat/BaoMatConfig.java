package vn.moc.orderapi.baomat;

import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// Ai được gọi gì, và kiểm "ai đang gọi" bằng cách nào.
// @EnableMethodSecurity: bật @PreAuthorize trên method (chạy qua proxy, như @Transactional).
// Chỉ phần "ai được gọi gì": chuỗi filter, CORS, cách đọc vai trò trong JWT. Phần ký, kiểm token nằm ở TokenConfig,
// phần đăng nhập (mật khẩu, AuthenticationManager) nằm ở DangNhapConfig. Tách ra để test lát cắt @WebMvcTest
// import được đúng class này mà không kéo theo database (xem bài unit test).
// @EnableConfigurationProperties: tự đăng ký CorsProperties, kể cả khi test không quét @ConfigurationPropertiesScan.
@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(CorsProperties.class)
public class BaoMatConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, BaoMatLoiHandler loi) throws Exception {
        http
            // CorsFilter đứng trước các filter xác thực: preflight OPTIONS của trình duyệt (không mang token)
            // được trả lời ngay, không bị 401. Luật lấy từ bean CorsConfigurationSource bên dưới.
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(quyen -> quyen
                .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh", "/auth/logout").permitAll()
                .requestMatchers(HttpMethod.GET, "/menu", "/menu/*").permitAll() // khách xem thực đơn không cần đăng nhập
                .requestMatchers("/menu", "/menu/*").hasRole("QUAN_LY")          // thêm, sửa, xóa món: chỉ quản lý
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/error").permitAll()                           // để lỗi vẫn trả được ProblemDetail
                .anyRequest().authenticated())                                   // mọi thứ khác: phải có token hợp lệ
            // CSRF lợi dụng việc trình duyệt TỰ gửi cookie kèm request tới trang khác. API này không dùng cookie
            // để xác thực: token nằm trong header Authorization, trình duyệt không tự gắn header đó, nên CSRF
            // không có gì để lợi dụng. Bật lại CSRF nếu có ngày chuyển token sang cookie (xem bài filter chain).
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Đọc header Authorization: Bearer ..., kiểm chữ ký và hạn của JWT bằng JwtDecoder bên dưới.
            .oauth2ResourceServer(rs -> rs
                .jwt(Customizer.withDefaults())
                .authenticationEntryPoint(loi)      // 401 từ token sai, hết hạn: thân ProblemDetail
                .accessDeniedHandler(loi))          // 403 từ luật URL
            .exceptionHandling(e -> e
                .authenticationEntryPoint(loi)      // 401 khi không có token
                .accessDeniedHandler(loi));
        return http.build();
    }

    // Trang đặt món của quán chạy ở tên miền khác (máy dev: http://localhost:5173) và gọi API từ trình duyệt.
    // Chỉ cho đúng các origin trong cấu hình, đúng các method và header API dùng.
    @Bean
    CorsConfigurationSource corsConfigurationSource(CorsProperties cors) {
        CorsConfiguration cauHinh = new CorsConfiguration();
        cauHinh.setAllowedOrigins(cors.allowedOrigins());
        cauHinh.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        cauHinh.setAllowedHeaders(List.of("Authorization", "Content-Type", "API-Version", "If-None-Match"));
        cauHinh.setExposedHeaders(List.of("X-Request-Id", "Location", "ETag"));   // để JavaScript đọc được các header này
        cauHinh.setMaxAge(3600L);                                         // trình duyệt nhớ kết quả preflight 1 giờ
        UrlBasedCorsConfigurationSource nguon = new UrlBasedCorsConfigurationSource();
        nguon.registerCorsConfiguration("/**", cauHinh);
        return nguon;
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
}
