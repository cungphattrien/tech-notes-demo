package vn.moc.orderapi;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

// Turn on auditing for JPA. Kept in its own configuration class (not on OrderApiApplication) so tests that build only
// a slice of the application (for example @WebMvcTest, with no JPA) are not forced to build the auditing part too.
@Configuration
@EnableJpaAuditing
public class AuditConfig {

    // "The current user" is the username in the SecurityContext: with a JWT, that is the sub claim (for example "thu-ngan").
    // A request that is not logged in has an AnonymousAuthenticationToken named "anonymousUser": do not record that name on the order.
    @Bean
    AuditorAware<String> currentUser() {
        return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .filter(auth -> !(auth instanceof AnonymousAuthenticationToken))
                .map(Authentication::getName);
    }
}
