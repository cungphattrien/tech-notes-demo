package vn.moc.orderapi.security;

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

// Who may call what, and how "who is calling" is checked.
// @EnableMethodSecurity: turns on @PreAuthorize on methods (works through a proxy, like @Transactional).
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(permission -> permission
                .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh", "/auth/logout").permitAll()
                .requestMatchers(HttpMethod.GET, "/menu", "/menu/*").permitAll() // customers can view the menu without logging in
                .requestMatchers("/menu", "/menu/*").hasRole("MANAGER")          // add, edit, delete an item: managers only
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/error").permitAll()                           // so errors can still return a ProblemDetail
                .anyRequest().authenticated())                                   // everything else: a valid token is required
            // The API uses no cookies, only the Authorization: Bearer <token> header, so it needs no CSRF token
            // and needs no session on the server (see the filter chain, CORS and CSRF lesson).
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Read the Authorization: Bearer ... header and check the signature and expiry of the JWT with the JwtDecoder below.
            .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults()));
        return http.build();
    }

    // By default Spring reads authorities from the "scope" claim (as "SCOPE_..."), and does not know our "roles" claim.
    // Without this bean, a token with "roles": ["MANAGER"] still gets 403 at every hasRole("MANAGER").
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter permission = new JwtGrantedAuthoritiesConverter();
        permission.setAuthoritiesClaimName("roles");
        permission.setAuthorityPrefix("ROLE_");                 // "MANAGER" -> "ROLE_MANAGER", exactly what hasRole needs
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(permission);
        return converter;
    }

    // "{bcrypt}$2a$10$...": the prefix names the algorithm, so the algorithm can change later and old passwords can still be checked.
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // Used by POST /auth/login: loads the account through AccountService and compares the password with PasswordEncoder.
    @Bean
    AuthenticationManager authenticationManager(AccountService accountService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(accountService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    // HS256: the same secret key signs (JwtEncoder) and verifies (JwtDecoder). Only order-api holds this key.
    @Bean
    SecretKey signingKey(JwtProperties jwt) {
        byte[] key = Base64.getDecoder().decode(jwt.secret());
        if (key.length < 32) {
            throw new IllegalStateException("moc.jwt.secret must be at least 32 bytes for HS256, it has " + key.length);
        }
        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey signingKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(signingKey));
    }

    // Check the signature, then the expiry and issuer. By default Spring allows a 60 second clock skew, so a token
    // that has expired can still be used for up to a minute. Here only order-api both signs and checks (the same clock),
    // so 5 seconds is enough.
    @Bean
    JwtDecoder jwtDecoder(SecretKey signingKey, JwtProperties jwt) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(signingKey).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(Duration.ofSeconds(5)),
                new JwtIssuerValidator(jwt.issuer())));
        return decoder;
    }

    // The system clock; tests replace it with a fixed clock to create an expired token.
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
