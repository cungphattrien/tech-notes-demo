package vn.moc.orderapi.baomat;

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

// Một refresh token đã cấp (bảng refresh_tokens, migration V6). Chỉ lưu mã băm, không lưu token gốc.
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
    private TaiKhoan taiKhoan;

    private String tokenHash;

    private UUID family;

    private Instant expiresAt;

    private Instant usedAt;                   // đã đổi lấy token mới lúc nào (null: chưa dùng)

    private Instant revokedAt;                // bị thu hồi lúc nào (null: chưa)

    private Instant createdAt;

    public RefreshToken(TaiKhoan taiKhoan, String tokenHash, UUID family, Instant expiresAt, Instant createdAt) {
        this.taiKhoan = taiKhoan;
        this.tokenHash = tokenHash;
        this.family = family;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }
}
