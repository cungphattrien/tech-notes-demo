package vn.moc.donhang;

import java.util.List;

// Kết quả nhập một file đơn: các đơn đọc được và các dòng lỗi. Một dòng sai không làm mất các dòng đúng.
public record KetQuaNhap(List<Order> donHopLe, List<DongLoi> dongLoi) {

    public KetQuaNhap {
        donHopLe = List.copyOf(donHopLe);
        dongLoi = List.copyOf(dongLoi);
    }
}
