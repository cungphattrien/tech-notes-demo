package vn.moc.orderapi.security;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // join fetch: we need the account (name, role) to issue a new access token.
    @Query("select r from RefreshToken r join fetch r.account where r.tokenHash = :tokenHash")
    Optional<RefreshToken> findByHash(String tokenHash);

    // Mark "used" ONLY IF nobody used it yet: when two requests send the same token only one request
    // updates 1 row, the other updates 0 rows and is treated as a reuse.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update RefreshToken r set r.usedAt = :at where r.id = :id and r.usedAt is null and r.revokedAt is null")
    int markUsed(long id, Instant at);

    // One DELETE statement, not loading each token and deleting them one by one (TokenCleanupJob).
    @Modifying
    @Query("delete from RefreshToken r where r.expiresAt < :at")
    int deleteExpiredBefore(Instant at);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update RefreshToken r set r.revokedAt = :at where r.family = :family and r.revokedAt is null")
    int revokeFamily(UUID family, Instant at);
}
