package vn.moc.donhang.thunghiem;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

// Một thời điểm duy nhất (Instant), nhìn từ ba nơi. Và LocalDateTime.now() trên hai máy đặt múi giờ khác nhau.
public class ThuCungMotLuc {

    public static void main(String[] args) {
        Instant luc = Instant.parse("2026-12-14T07:05:00Z");      // Hùng bấm "đặt món"
        System.out.println("Instant:                 " + luc);
        System.out.println("ở Việt Nam:              " + luc.atZone(ZoneId.of("Asia/Ho_Chi_Minh")));
        System.out.println("ở Singapore:             " + luc.atZone(ZoneId.of("Asia/Singapore")));
        System.out.println("ở UTC (offset +00:00):   " + luc.atOffset(ZoneOffset.UTC));

        // Cùng thời điểm đó, LocalDateTime.now() trên máy thu ngân (giờ Việt Nam) và máy chủ (giờ UTC):
        LocalDateTime mayThuNgan = LocalDateTime.now(Clock.fixed(luc, ZoneId.of("Asia/Ho_Chi_Minh")));
        LocalDateTime mayChu = LocalDateTime.now(Clock.fixed(luc, ZoneOffset.UTC));
        System.out.println("LocalDateTime máy thu ngân: " + mayThuNgan);
        System.out.println("LocalDateTime máy chủ:      " + mayChu);
        System.out.println("hai giá trị bằng nhau?      " + mayThuNgan.equals(mayChu));
    }
}
