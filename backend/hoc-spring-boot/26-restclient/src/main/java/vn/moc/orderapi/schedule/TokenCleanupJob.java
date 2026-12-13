package vn.moc.orderapi.schedule;

import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.security.RefreshTokenRepository;

// 3 a.m. every day (Vietnam time): delete expired refresh tokens. The refresh_tokens table does not grow forever.
@Component
public class TokenCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(TokenCleanupJob.class);

    private final RefreshTokenRepository tokens;
    private final Clock clock;

    public TokenCleanupJob(RefreshTokenRepository tokens, Clock clock) {
        this.tokens = tokens;
        this.clock = clock;
    }

    // cron with 6 fields: second minute hour day month weekday. zone: "3 a.m." is 3 a.m. in Vietnam, not the server's.
    @Scheduled(cron = "${moc.token-cleanup.cron:0 0 3 * * *}", zone = "Asia/Ho_Chi_Minh")
    @Transactional
    public int cleanUp() {
        int deletedCount = tokens.deleteExpiredBefore(Instant.now(clock));
        log.info("Refresh token cleanup: deleted {} expired tokens", deletedCount);
        return deletedCount;
    }
}
