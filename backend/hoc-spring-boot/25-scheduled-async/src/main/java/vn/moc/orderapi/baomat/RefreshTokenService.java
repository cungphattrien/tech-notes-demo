package vn.moc.orderapi.baomat;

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

// Cấp, đổi và thu hồi refresh token. Mỗi lần đổi (rotation): token cũ thành "đã dùng", cấp token mới cùng family.
// Một token "đã dùng" mà còn được gửi lên nghĩa là có người giữ bản sao: thu hồi cả family.
@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private final RefreshTokenRepository tokens;
    private final JwtProperties jwt;
    private final Clock dongHo;

    public RefreshTokenService(RefreshTokenRepository tokens, JwtProperties jwt, Clock dongHo) {
        this.tokens = tokens;
        this.jwt = jwt;
        this.dongHo = dongHo;
    }

    // Token mới cấp: giá trị gốc (chỉ trả cho client một lần) và tài khoản của nó.
    public record DaCap(String giaTri, TaiKhoan taiKhoan) {
    }

    // Đăng nhập: bắt đầu một family mới.
    @Transactional
    public String capMoi(TaiKhoan taiKhoan) {
        return cap(taiKhoan, UUID.randomUUID());
    }

    // POST /auth/refresh. noRollbackFor: khi phát hiện dùng lại, việc thu hồi family phải được commit
    // dù method kết thúc bằng exception (xem bài @Transactional về luật rollback).
    @Transactional(noRollbackFor = RefreshTokenKhongHopLeException.class)
    public DaCap doi(String giaTri) {
        Instant bayGio = dongHo.instant();
        RefreshToken cu = tokens.timTheoHash(bam(giaTri))
                .orElseThrow(() -> new RefreshTokenKhongHopLeException("Refresh token không tồn tại"));
        if (cu.getRevokedAt() != null) {
            throw new RefreshTokenKhongHopLeException("Refresh token đã bị thu hồi");
        }
        if (cu.getExpiresAt().isBefore(bayGio)) {
            throw new RefreshTokenKhongHopLeException("Refresh token đã hết hạn");
        }
        if (tokens.danhDauDaDung(cu.getId(), bayGio) == 0) {
            int soToken = tokens.thuHoiCaHo(cu.getFamily(), bayGio);
            log.warn("Refresh token của {} bị dùng lại: thu hồi {} token của family {}",
                    cu.getTaiKhoan().getUsername(), soToken, cu.getFamily());
            throw new RefreshTokenKhongHopLeException("Refresh token đã được dùng");
        }
        return new DaCap(cap(cu.getTaiKhoan(), cu.getFamily()), cu.getTaiKhoan());
    }

    // POST /auth/logout: thu hồi cả family của token này. Token không có thì coi như đã đăng xuất.
    @Transactional
    public void thuHoi(String giaTri) {
        tokens.timTheoHash(bam(giaTri)).ifPresent(t -> tokens.thuHoiCaHo(t.getFamily(), dongHo.instant()));
    }

    private String cap(TaiKhoan taiKhoan, UUID family) {
        byte[] ngauNhien = new byte[32];                     // 256 bit ngẫu nhiên: không đoán được
        NGAU_NHIEN.nextBytes(ngauNhien);
        String giaTri = Base64.getUrlEncoder().withoutPadding().encodeToString(ngauNhien);
        Instant bayGio = dongHo.instant();
        tokens.save(new RefreshToken(taiKhoan, bam(giaTri), family, bayGio.plus(jwt.refreshThoiHan()), bayGio));
        return giaTri;
    }

    // SHA-256, không phải BCrypt: token đã là 256 bit ngẫu nhiên nên không dò được bằng từ điển,
    // và cần tra theo mã băm (BCrypt mỗi lần băm ra một kết quả khác nên không tra được).
    static String bam(String giaTri) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(giaTri.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
