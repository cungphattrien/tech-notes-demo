package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.LongSummaryStatistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Báo cáo cuối ngày viết bằng Stream: chỉ đơn đã thu tiền (PAID, DONE) được tính.
class DoanhThuTest {

    ThucDon thucDon;
    SoDonTrongNgay so;

    @BeforeEach
    void chuanBi() {
        thucDon = ThucDon.cuaQuanMoc();
        so = new SoDonTrongNgay();
    }

    Order don(String khach, String ma, int soLuong, OrderStatus... trangThai) {
        Order d = new Order(khach);
        d.themMon(thucDon.goi(ma), soLuong);
        so.nhan(d);
        for (OrderStatus t : trangThai) {
            d.chuyenSang(t);
        }
        return d;
    }

    @Test
    void doanhThuChiTinhDonDaThuTien() {
        don("Lan", "tra-dao", 2, OrderStatus.PAID, OrderStatus.DONE);   // 90.000
        don("Mai", "ca-phe-sua", 1, OrderStatus.CANCELLED);              // hủy: không tính
        don("Bảo", "bac-xiu", 1);                                        // chưa trả: không tính
        don("Hùng", "banh-mi-que", 2, OrderStatus.PAID);                 // 30.000

        assertEquals(120_000, so.doanhThu());
    }

    @Test
    void thongKeTrongMotLanDuyet() {
        don("Lan", "tra-dao", 2, OrderStatus.PAID);          // 90.000
        don("Hùng", "banh-mi-que", 2, OrderStatus.PAID);     // 30.000

        LongSummaryStatistics tk = so.thongKeDonDaThu();
        assertEquals(2, tk.getCount());
        assertEquals(30_000, tk.getMin());
        assertEquals(90_000, tk.getMax());
        assertEquals(60_000.0, tk.getAverage());
    }

    @Test
    void khachChiNhieuNhatGopCacDonCuaCungKhach() {
        don("Lan", "banh-mi-que", 4, OrderStatus.PAID);      // 60.000
        don("lan ", "ca-phe-sua", 1, OrderStatus.PAID);      // 35.000: cùng khách Lan, tổng 95.000
        don("Hùng", "tra-dao", 2, OrderStatus.PAID);         // 90.000

        assertEquals(new KhachChiTieu("lan", 95_000), so.khachChiNhieuNhat().orElseThrow());
    }

    @Test
    void chuaThuDuocDonNaoThiKhongCoKhachChiNhieuNhat() {
        don("Lan", "tra-dao", 1);

        assertTrue(so.khachChiNhieuNhat().isEmpty());
        assertEquals(0, so.doanhThu());
    }

    @Test
    void khachTrongNgayKhongVoKhiMotKhachCoNhieuDon() {
        don("Mai", "tra-dao", 1);
        don("Lan", "tra-dao", 1);
        don("mai ", "ca-phe-sua", 1);                         // toMap không có hàm gộp sẽ ném lỗi ở đây

        assertEquals(List.of("Mai", "Lan"), List.copyOf(so.khachTrongNgay()));
    }
}
