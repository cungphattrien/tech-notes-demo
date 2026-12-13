package vn.moc.orderapi.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Issue, exchange and revoke refresh tokens. At each exchange (rotation): the old token becomes "used" and a new token of the same family is issued.
// A token that is "used" but still sent again means someone holds a copy: revoke the whole family.
@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository tokens;
    private final JwtProperties jwt;
    private final Clock clock;

    public RefreshTokenService(RefreshTokenRepository tokens, JwtProperties jwt, Clock clock) {
        this.tokens = tokens;
        this.jwt = jwt;
        this.clock = clock;
    }

    // A newly issued token: the original value (returned to the client only once) and its account.
    public record Issued(String value, Account account) {
    }

    // Login: start a new family.
    @Transactional
    public String issueNew(Account account) {
        return issue(account, UUID.randomUUID());
    }

    // POST /auth/refresh. noRollbackFor: when a reuse is detected, the revocation of the family must be committed
    // even if the method ends with an exception (see the @Transactional lesson on rollback rules).
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Issued refresh(String value) {
        Instant now = clock.instant();
        RefreshToken old = tokens.findByHash(hash(value))
                .orElseThrow(() -> new InvalidRefreshTokenException("The refresh token does not exist"));
        if (old.getRevokedAt() != null) {
            throw new InvalidRefreshTokenException("The refresh token has been revoked");
        }
        if (old.getExpiresAt().isBefore(now)) {
            throw new InvalidRefreshTokenException("The refresh token has expired");
        }
        if (tokens.markUsed(old.getId(), now) == 0) {
            int soToken = tokens.revokeFamily(old.getFamily(), now);
            log.warn("Refresh token of {} was reused: revoking {} tokens of family {}",
                    old.getAccount().getUsername(), soToken, old.getFamily());
            throw new InvalidRefreshTokenException("The refresh token has already been used");
        }
        return new Issued(issue(old.getAccount(), old.getFamily()), old.getAccount());
    }

    // POST /auth/logout: revoke the whole family of this token. A token that does not exist counts as already logged out.
    @Transactional
    public void revoke(String value) {
        tokens.findByHash(hash(value)).ifPresent(t -> tokens.revokeFamily(t.getFamily(), clock.instant()));
    }

    private String issue(Account account, UUID family) {
        byte[] random = new byte[32];                     // 256 random bits: cannot be guessed
        RANDOM.nextBytes(random);
        String value = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        Instant now = clock.instant();
        tokens.save(new RefreshToken(account, hash(value), family, now.plus(jwt.refreshExpiry()), now));
        return value;
    }

    // SHA-256, not BCrypt: the token is already 256 random bits so a dictionary cannot find it,
    // and it must be looked up by hash (BCrypt gives a different result at every hashing so it cannot be looked up).
    static String hash(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
