package vn.moc.flashsale;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

interface TonKhoThoRepository extends JpaRepository<TonKhoTho, String> {

    /** Khóa bi quan: với PostgreSQL, Hibernate gửi SELECT ... FOR NO KEY UPDATE, người đến sau phải chờ cho tới khi transaction này kết thúc. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TonKhoTho t where t.mon = :mon")
    Optional<TonKhoTho> khoaDeDoc(@Param("mon") String mon);

    /** Trừ nguyên tử: điều kiện còn hàng nằm ngay trong câu UPDATE. Trả về số dòng đã sửa (0 nghĩa là hết hàng). */
    @Modifying
    @Query("update TonKhoTho t set t.soLuong = t.soLuong - 1 where t.mon = :mon and t.soLuong > 0")
    int truMotNeuCon(@Param("mon") String mon);
}

interface TonKhoRepository extends JpaRepository<TonKho, String> {}

interface DonHangRepository extends JpaRepository<DonHang, Long> {}
