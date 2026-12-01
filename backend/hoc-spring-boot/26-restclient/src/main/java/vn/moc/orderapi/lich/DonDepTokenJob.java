package vn.moc.orderapi.lich;

import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.baomat.RefreshTokenRepository;

// 3 giờ sáng mỗi ngày (giờ Việt Nam): xóa các refresh token đã hết hạn. Bảng refresh_tokens không phình mãi.
@Component
public class DonDepTokenJob {

    private static final Logger log = LoggerFactory.getLogger(DonDepTokenJob.class);

    private final RefreshTokenRepository tokens;
    private final Clock dongHo;

    public DonDepTokenJob(RefreshTokenRepository tokens, Clock dongHo) {
        this.tokens = tokens;
        this.dongHo = dongHo;
    }

    // cron 6 trường: giây phút giờ ngày tháng thứ. zone: "3 giờ" là 3 giờ ở Việt Nam, không phải của máy chủ.
    @Scheduled(cron = "${moc.don-token.cron:0 0 3 * * *}", zone = "Asia/Ho_Chi_Minh")
    @Transactional
    public int donDep() {
        int soXoa = tokens.xoaHetHanTruoc(Instant.now(dongHo));
        log.info("Dọn refresh token: đã xóa {} token hết hạn", soXoa);
        return soXoa;
    }
}
