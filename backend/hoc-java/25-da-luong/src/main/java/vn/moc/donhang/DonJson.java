package vn.moc.donhang;

import java.time.Instant;
import java.util.List;

// Một đơn trong file JSON: hình dạng của FILE, không phải của Order.
// Order có constructor private, Builder, quy tắc giảm giá là một interface: Jackson không tự dựng lại được.
// Record thì Jackson đọc ghi được ngay: tên thành phần là tên trường JSON, constructor là cách tạo.
// datLuc: Instant, Jackson 3 ghi thành chuỗi ISO-8601 theo UTC, ví dụ "2026-12-14T07:05:00Z". File cũ không có
// trường này thì datLuc là null.
public record DonJson(String khach, OrderStatus trangThai, String diaChiGiao, String soDienThoai,
                      String ghiChu, List<DongJson> dong, Instant datLuc) {

    // File cũ hoặc gõ tay có thể thiếu "dong": coi như đơn chưa có món, thay vì để null đi sâu vào code.
    public DonJson {
        dong = dong == null ? List.of() : List.copyOf(dong);
    }
}
