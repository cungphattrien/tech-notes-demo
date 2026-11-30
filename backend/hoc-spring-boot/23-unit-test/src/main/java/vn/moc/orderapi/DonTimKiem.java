package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

// Các điều kiện tìm đơn, lấy từ query string: GET /orders?khach=Lan&trangThai=PAID&trangThai=DONE
//   &tu=2026-11-20T00:00&den=2026-11-21T00:00&mon=1&mon=3&nguoiTao=thu-ngan&tongTu=100000
// Spring MVC tạo record này bằng constructor, mỗi tham số khớp một thành phần theo tên. Mọi điều kiện đều không bắt buộc.
public record DonTimKiem(
        String khach,
        List<OrderStatus> trangThai,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime tu,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime den,
        List<Long> mon,
        String nguoiTao,
        Long tongTu) {
}
