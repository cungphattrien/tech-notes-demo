package vn.moc.orders.experiments;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

// One single moment (Instant) seen from three places. And LocalDateTime.now() on two machines set to different time zones.
public class TrySameInstant {

    public static void main(String[] args) {
        Instant clockAt = Instant.parse("2026-12-14T07:05:00Z");      // Hùng presses "place order"
        System.out.println("Instant:                 " + clockAt);
        System.out.println("in Vietnam:              " + clockAt.atZone(ZoneId.of("Asia/Ho_Chi_Minh")));
        System.out.println("in Singapore:            " + clockAt.atZone(ZoneId.of("Asia/Singapore")));
        System.out.println("in UTC (offset +00:00):  " + clockAt.atOffset(ZoneOffset.UTC));

        // At that same moment, LocalDateTime.now() on the cashier machine (Vietnam time) and on the server (UTC time):
        LocalDateTime cashierMachine = LocalDateTime.now(Clock.fixed(clockAt, ZoneId.of("Asia/Ho_Chi_Minh")));
        LocalDateTime server = LocalDateTime.now(Clock.fixed(clockAt, ZoneOffset.UTC));
        System.out.println("cashier LocalDateTime:      " + cashierMachine);
        System.out.println("server LocalDateTime:       " + server);
        System.out.println("are the two values equal?   " + cashierMachine.equals(server));
    }
}
