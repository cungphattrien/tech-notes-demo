package vn.moc.orderapi.security;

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

// Who may call what, and how "who is calling" is checked.
// @EnableMethodSecurity: turns on @PreAuthorize on methods (works through a proxy, like @Transactional).
// Only the "who may call what" part: the filter chain, CORS, how roles are read from the JWT. Signing and checking tokens is in TokenConfig,
// the login part (password, AuthenticationManager) is in LoginConfig. Split out so the @WebMvcTest slice test
// this exact class can be imported without pulling in the database (see the unit test lesson).
// @EnableConfigurationProperties: registers CorsProperties by itself, even when the test does not scan @ConfigurationPropertiesScan.
@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(CorsProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, SecurityErrorHandler errors) throws Exception {
        http
            // CorsFilter sits before the authentication filters: the browser's OPTIONS preflight (it carries no token)
            // is answered at once, without a 401. The rules come from the CorsConfigurationSource bean below.
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(permission -> permission
                .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh", "/auth/logout").permitAll()
                .requestMatchers(HttpMethod.GET, "/menu", "/menu/*").permitAll() // customers can view the menu without logging in
                .requestMatchers("/menu", "/menu/*").hasRole("MANAGER")          // add, edit, delete an item: managers only
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/error").permitAll()                           // so errors can still return a ProblemDetail
                .anyRequest().authenticated())                                   // everything else: a valid token is required
            // CSRF abuses the fact that the browser SENDS cookies by itself with a request to another site. This API uses no cookies
            // to authenticate: the token is in the Authorization header, the browser does not attach that header by itself, so CSRF
            // so there is nothing to abuse. Turn CSRF back on if the token ever moves into a cookie (see the filter chain lesson).
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Read the Authorization: Bearer ... header and check the signature and expiry of the JWT with the JwtDecoder below.
            .oauth2ResourceServer(rs -> rs
                .jwt(Customizer.withDefaults())
                .authenticationEntryPoint(errors)      // 401 from a wrong or expired token: the ProblemDetail body
                .accessDeniedHandler(errors))          // 403 from the URL rule
            .exceptionHandling(e -> e
                .authenticationEntryPoint(errors)      // 401 when there is no token
                .accessDeniedHandler(errors));
        return http.build();
    }

    // The shop's ordering page runs on another domain (dev machine: http://localhost:5173) and calls the API from the browser.
    // Allow only the origins in the configuration, and only the methods and headers the API uses.
    @Bean
    CorsConfigurationSource corsConfigurationSource(CorsProperties cors) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(cors.allowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "API-Version", "If-None-Match"));
        config.setExposedHeaders(List.of("X-Request-Id", "Location", "ETag"));   // so JavaScript can read these headers
        config.setMaxAge(3600L);                                         // the browser remembers the preflight result for 1 hour
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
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
}
