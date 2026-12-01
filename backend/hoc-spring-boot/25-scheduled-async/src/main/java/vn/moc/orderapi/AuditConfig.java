package vn.moc.orderapi;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

// Bật auditing cho JPA. Để ở class cấu hình riêng (không đặt trên OrderApiApplication), để các test chỉ dựng
// một lát ứng dụng (ví dụ @WebMvcTest, không có JPA) không bị bắt dựng thêm phần auditing.
@Configuration
@EnableJpaAuditing
public class AuditConfig {

    // "Người đang làm" là tên đăng nhập trong SecurityContext: với JWT, đó là claim sub (ví dụ "thu-ngan").
    // Request chưa đăng nhập có AnonymousAuthenticationToken tên "anonymousUser": không ghi tên đó vào đơn.
    @Bean
    AuditorAware<String> nguoiDangLam() {
        return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .filter(auth -> !(auth instanceof AnonymousAuthenticationToken))
                .map(Authentication::getName);
    }
}
