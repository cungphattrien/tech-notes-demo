package vn.moc.orderapi.baomat;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // join fetch: cần tài khoản (tên, vai trò) để cấp access token mới.
    @Query("select r from RefreshToken r join fetch r.taiKhoan where r.tokenHash = :tokenHash")
    Optional<RefreshToken> timTheoHash(String tokenHash);

    // Đánh dấu "đã dùng" CHỈ KHI chưa ai dùng: hai request cùng gửi một token thì chỉ một request
    // được cập nhật 1 dòng, request kia được 0 dòng và bị coi là dùng lại.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update RefreshToken r set r.usedAt = :luc where r.id = :id and r.usedAt is null and r.revokedAt is null")
    int danhDauDaDung(long id, Instant luc);

    // Một câu DELETE, không tải từng token lên rồi xóa từng cái (DonDepTokenJob).
    @Modifying
    @Query("delete from RefreshToken r where r.expiresAt < :luc")
    int xoaHetHanTruoc(Instant luc);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update RefreshToken r set r.revokedAt = :luc where r.family = :family and r.revokedAt is null")
    int thuHoiCaHo(UUID family, Instant luc);
}
