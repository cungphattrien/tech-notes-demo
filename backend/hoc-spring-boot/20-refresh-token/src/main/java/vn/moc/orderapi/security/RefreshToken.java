package vn.moc.orderapi.security;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// An issued refresh token (table refresh_tokens, migration V6). Only the hash is stored, not the original token.
@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private Account account;

    private String tokenHash;

    private UUID family;

    private Instant expiresAt;

    private Instant usedAt;                   // when it was exchanged for a new token (null: not used yet)

    private Instant revokedAt;                // when it was revoked (null: not yet)

    private Instant createdAt;

    public RefreshToken(Account account, String tokenHash, UUID family, Instant expiresAt, Instant createdAt) {
        this.account = account;
        this.tokenHash = tokenHash;
        this.family = family;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }
}
