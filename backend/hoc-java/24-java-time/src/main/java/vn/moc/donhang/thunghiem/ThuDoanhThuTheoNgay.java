package vn.moc.donhang.thunghiem;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import vn.moc.donhang.Order;
import vn.moc.donhang.OrderStatus;
import vn.moc.donhang.SoDonTrongNgay;
import vn.moc.donhang.ThucDon;

// Ba đơn quanh nửa đêm. Doanh thu "theo ngày" ra khác nhau tùy ngày được tính theo múi giờ nào.
public class ThuDoanhThuTheoNgay {

    public static void main(String[] args) {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        SoDonTrongNgay so = new SoDonTrongNgay();
        so.nhan(don(thucDon, "Lan", "2026-12-13T16:30:00Z"));   // 23:30 ngày 13 ở Việt Nam
        so.nhan(don(thucDon, "Hùng", "2026-12-13T17:30:00Z"));  // 00:30 ngày 14 ở Việt Nam
        so.nhan(don(thucDon, "Mai", "2026-12-14T03:00:00Z"));   // 10:00 ngày 14 ở Việt Nam

        System.out.println("theo ngày UTC:      " + so.doanhThuTheoNgay(ZoneOffset.UTC));
        System.out.println("theo ngày Việt Nam: " + so.doanhThuTheoNgay(ZoneId.of("Asia/Ho_Chi_Minh")));
    }

    // Mỗi đơn 1 cà phê sữa (35.000), đã trả tiền, đặt lúc luc (giờ UTC, chữ Z ở cuối).
    static Order don(ThucDon thucDon, String khach, String luc) {
        Order d = new Order(khach);
        d.themMon(thucDon.goi("ca-phe-sua"), 1);
        d.ghiGioDat(Instant.parse(luc));
        d.chuyenSang(OrderStatus.PAID);
        return d;
    }
}
