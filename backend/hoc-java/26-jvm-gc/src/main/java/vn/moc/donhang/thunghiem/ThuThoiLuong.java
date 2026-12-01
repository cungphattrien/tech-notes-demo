package vn.moc.donhang.thunghiem;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import vn.moc.donhang.Order;
import vn.moc.donhang.SoDonTrongNgay;
import vn.moc.donhang.ThucDon;

// Duration (khoảng thời gian tính bằng giây) và Period (tính bằng ngày, tháng, năm trên lịch).
public class ThuThoiLuong {

    public static void main(String[] args) {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        Clock bayGio = Clock.fixed(Instant.parse("2026-12-14T07:20:00Z"), ZoneOffset.UTC);   // 14:20 ở quán
        SoDonTrongNgay so = new SoDonTrongNgay(bayGio);
        so.nhan(don(thucDon, "Lan", "2026-12-14T07:01:00Z"));    // chờ 19 phút
        so.nhan(don(thucDon, "Hùng", "2026-12-14T07:12:00Z"));   // chờ 8 phút
        for (Order d : so.donChoQua(Duration.ofMinutes(15))) {
            System.out.println("chờ quá 15 phút: " + d.getCustomerName() + ", đã chờ "
                    + Duration.between(d.getDatLuc(), bayGio.instant()).toMinutes() + " phút");
        }

        // Ngày đổi sang giờ mùa hè ở Paris: 02:00 nhảy thẳng lên 03:00, ngày đó chỉ có 23 giờ.
        ZonedDateTime truocDoiGio = ZonedDateTime.of(2026, 3, 28, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
        System.out.println("cộng Period 1 ngày:    " + truocDoiGio.plus(Period.ofDays(1)));
        System.out.println("cộng Duration 24 giờ:  " + truocDoiGio.plus(Duration.ofHours(24)));
    }

    static Order don(ThucDon thucDon, String khach, String luc) {
        Order d = new Order(khach);
        d.themMon(thucDon.goi("bac-xiu"), 1);
        d.ghiGioDat(Instant.parse(luc));
        return d;
    }
}
