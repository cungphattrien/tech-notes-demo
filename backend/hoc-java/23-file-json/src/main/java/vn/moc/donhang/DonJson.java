package vn.moc.donhang;

import java.util.List;

// Một đơn trong file JSON: hình dạng của FILE, không phải của Order.
// Order có constructor private, Builder, quy tắc giảm giá là một interface: Jackson không tự dựng lại được.
// Record thì Jackson đọc ghi được ngay: tên thành phần là tên trường JSON, constructor là cách tạo.
public record DonJson(String khach, OrderStatus trangThai, String diaChiGiao, String soDienThoai,
                      String ghiChu, List<DongJson> dong) {

    // File cũ hoặc gõ tay có thể thiếu "dong": coi như đơn chưa có món, thay vì để null đi sâu vào code.
    public DonJson {
        dong = dong == null ? List.of() : List.copyOf(dong);
    }
}
