package vn.moc.orderapi;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

// Từng điều kiện tìm đơn là một Specification nhỏ. Điều kiện nào người dùng không nhập thì không thêm vào,
// nên câu SQL chỉ có đúng các điều kiện được dùng.
public final class DonSpecs {

    private DonSpecs() {
    }

    // Ghép các điều kiện có giá trị thành một Specification (AND). Không có điều kiện nào: lấy mọi đơn.
    public static Specification<Order> theo(DonTimKiem tim) {
        List<Specification<Order>> dk = new ArrayList<>();
        if (tim.khach() != null) {
            dk.add(cuaKhach(tim.khach()));
        }
        if (tim.trangThai() != null && !tim.trangThai().isEmpty()) {
            dk.add(trangThaiTrong(tim.trangThai()));
        }
        if (tim.tu() != null) {
            dk.add(taoTu(tim.tu()));
        }
        if (tim.den() != null) {
            dk.add(taoTruoc(tim.den()));
        }
        if (tim.mon() != null && !tim.mon().isEmpty()) {
            dk.add(coMotTrongCacMon(tim.mon()));
        }
        if (tim.nguoiTao() != null) {
            dk.add(taoBoi(tim.nguoiTao()));
        }
        if (tim.tongTu() != null) {
            dk.add(tongTienTu(tim.tongTu()));
        }
        return dk.isEmpty() ? Specification.unrestricted() : Specification.allOf(dk);
    }

    public static Specification<Order> cuaKhach(String khach) {
        return (root, query, cb) -> cb.equal(root.get("customerName"), khach);
    }

    public static Specification<Order> trangThaiTrong(Collection<OrderStatus> trangThai) {
        return (root, query, cb) -> root.get("status").in(trangThai);
    }

    // Khoảng thời gian nửa mở [tu, den): đơn lúc đúng 00:00 ngày hôm sau không bị tính vào hôm trước.
    public static Specification<Order> taoTu(LocalDateTime tu) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), tu);
    }

    public static Specification<Order> taoTruoc(LocalDateTime den) {
        return (root, query, cb) -> cb.lessThan(root.get("createdAt"), den);
    }

    // Đơn có ít nhất một dòng là một trong các món này. Dùng EXISTS (truy vấn con), không join:
    // join với order_lines làm đơn có hai món khớp xuất hiện hai lần (xem DonSpecsTest).
    public static Specification<Order> coMotTrongCacMon(Collection<Long> menuItemIds) {
        return (root, query, cb) -> {
            Subquery<Long> dong = query.subquery(Long.class);
            Root<OrderLine> l = dong.from(OrderLine.class);
            dong.select(l.get("id"))
                    .where(cb.equal(l.get("order"), root), l.get("menuItem").get("id").in(menuItemIds));
            return cb.exists(dong);
        };
    }

    // Cách đầu tiên (sai): join thẳng vào các dòng. Giữ lại để test cho thấy đơn bị lặp.
    public static Specification<Order> coMonBangJoin(Collection<Long> menuItemIds) {
        return (root, query, cb) -> root.join("lines").get("menuItem").get("id").in(menuItemIds);
    }

    // Tổng tiền không phải một cột: nó là tổng quantity * unit_price của các dòng (Order.getTotal() tính trong Java).
    // Vì vậy so bằng một truy vấn con có sum. Đơn chưa có dòng nào thì sum là null và không khớp.
    public static Specification<Order> tongTienTu(long tongTu) {
        return (root, query, cb) -> {
            Subquery<Long> tong = query.subquery(Long.class);
            Root<OrderLine> l = tong.from(OrderLine.class);
            tong.select(cb.sum(cb.prod(l.<Long>get("unitPrice"), l.<Integer>get("quantity")).as(Long.class)))
                    .where(cb.equal(l.get("order"), root));
            return cb.greaterThanOrEqualTo(tong, tongTu);
        };
    }

    public static Specification<Order> taoBoi(String nguoiTao) {
        return (root, query, cb) -> cb.equal(root.get("createdBy"), nguoiTao);
    }
}
