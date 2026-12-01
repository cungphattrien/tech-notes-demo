package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// JpaSpecificationExecutor: thêm findAll(Specification, Pageable), count(Specification), findBy(Specification, ...).
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    // Một đơn cùng mọi dòng món và món của từng dòng, trong MỘT câu SQL (join fetch).
    // Dùng khi biết chắc sẽ đọc hết các dòng: xem đơn, sửa hay xóa một dòng.
    @Query("""
            select o from Order o
            left join fetch o.lines l
            left join fetch l.menuItem
            where o.id = :id""")
    Optional<Order> timDayDu(@Param("id") long id);

    // Đơn ở một trạng thái, tạo trong khoảng [tu, den] (NhacDonJob).
    List<Order> findByStatusAndCreatedAtBetween(OrderStatus status, java.time.LocalDateTime tu, java.time.LocalDateTime den);

    // Projection trên query method: Spring Data chỉ chọn các cột mà DonTomTat cần.
    List<DonTomTat> findTop5ByStatusOrderByIdDesc(OrderStatus status);

    // Phân trang theo con trỏ: lấy các đơn có id nhỏ hơn đơn cuối của trang trước, mới nhất trước.
    // Điều kiện "id < ?" đi thẳng tới vị trí qua chỉ mục khóa chính, không đếm và bỏ qua các dòng đứng trước.
    List<DonTomTat> findByIdLessThanOrderByIdDesc(Long id, Limit gioiHan);

    // Trang đầu tiên: chưa có con trỏ.
    List<DonTomTat> findAllByOrderByIdDesc(Limit gioiHan);

    // Chỉ lấy một cột: đủ để làm ETag mà không phải tải đơn cùng mọi dòng món.
    @Query("select o.updatedAt from Order o where o.id = :id")
    Optional<LocalDateTime> thoiDiemSua(@Param("id") long id);
}
