package vn.moc.orderapi.security;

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

// Sign and verify the JWT (HS256) with the key moc.jwt.secret. Split from SecurityConfig (see the unit test lesson).
@Configuration
public class TokenConfig {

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
