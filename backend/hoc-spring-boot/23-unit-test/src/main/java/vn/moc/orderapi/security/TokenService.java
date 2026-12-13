package vn.moc.orderapi.security;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

// Create an access token (JWT) for someone who has logged in, with the role in the "roles" claim.
@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final JwtProperties jwt;
    private final Clock clock;

    public TokenService(JwtEncoder encoder, JwtProperties jwt, Clock clock) {
        this.encoder = encoder;
        this.jwt = jwt;
        this.clock = clock;
    }

    public record Token(String value, long expiresInSeconds) {
    }

    // The role lives INSIDE the token: changing an account's role takes effect only from the next token.
    // That is one reason an access token lives short (15 minutes).
    public Token createAccessToken(String username, Role role) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwt.issuer())                     // who issued the token
                .subject(username)                        // whose token this is
                .issuedAt(now)
                .expiresAt(now.plus(jwt.expiry()))    // expiry: after this moment the token is rejected
                .claim("roles", List.of(role.name()))   // ["MANAGER"]
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String value = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(value, jwt.expiry().toSeconds());
    }
}
