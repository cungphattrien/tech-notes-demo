package vn.moc.donhang.thunghiem;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import vn.moc.donhang.GiamGioVang;
import vn.moc.donhang.Order;
import vn.moc.donhang.ThucDon;

// Giờ vàng 14:00-16:00 trên một máy chủ chạy giờ UTC. Lúc đó ở quán là 14:05.
public class ThuGioVang {

    public static void main(String[] args) {
        Clock mayChuUtc = Clock.fixed(Instant.parse("2026-12-14T07:05:00Z"), ZoneOffset.UTC);
        Order don = new Order("Hùng");
        don.themMon(ThucDon.cuaQuanMoc().goi("tra-dao"), 2);          // 90.000

        GiamGioVang cu = new GiamGioVang(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, mayChuUtc);
        GiamGioVang moi = new GiamGioVang(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, mayChuUtc, GiamGioVang.GIO_QUAN);

        System.out.println("giờ máy chủ thấy:        " + LocalTime.now(mayChuUtc));
        System.out.println("giảm theo múi giờ máy:   " + cu.giam(don));
        System.out.println("giảm theo giờ của quán:  " + moi.giam(don));
    }
}
