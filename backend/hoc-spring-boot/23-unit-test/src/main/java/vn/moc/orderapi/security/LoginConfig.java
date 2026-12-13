package vn.moc.orderapi.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

// Login with a name and password: needs AccountService, which means a database. Split from SecurityConfig (see the unit test lesson).
@Configuration
public class LoginConfig {

    // "{bcrypt}$2a$10$...": the prefix names the algorithm, so the algorithm can change later and old passwords can still be checked.
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // Used by POST /auth/login: loads the account through AccountService and compares the password with PasswordEncoder.
    @Bean
    AuthenticationManager authenticationManager(AccountService account, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(account);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
