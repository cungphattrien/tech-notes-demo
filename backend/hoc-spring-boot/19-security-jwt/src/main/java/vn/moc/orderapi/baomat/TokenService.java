package vn.moc.orderapi.baomat;

import java.time.Clock;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

// Tạo access token (JWT) cho một người đã đăng nhập.
@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final JwtProperties jwt;
    private final Clock dongHo;

    public TokenService(JwtEncoder encoder, JwtProperties jwt, Clock dongHo) {
        this.encoder = encoder;
        this.jwt = jwt;
        this.dongHo = dongHo;
    }

    public record Token(String giaTri, long hetHanSauGiay) {
    }

    public Token taoAccessToken(String username) {
        Instant bayGio = dongHo.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwt.issuer())                     // ai phát hành token
                .subject(username)                        // token này của ai
                .issuedAt(bayGio)
                .expiresAt(bayGio.plus(jwt.thoiHan()))    // hết hạn: sau thời điểm này token bị từ chối
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String giaTri = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(giaTri, jwt.thoiHan().toSeconds());
    }
}
