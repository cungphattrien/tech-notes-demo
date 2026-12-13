package vn.moc.orders.experiments;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

// Formatting and reading dates and times the Vietnamese way: dd/MM/yyyy HH:mm. Two traps: YYYY and 31/02.
public class TryFormatting {

    public static void main(String[] args) {
        Locale vi = Locale.of("vi", "VN");
        DateTimeFormatter correct = DateTimeFormatter.ofPattern("dd/MM/yyyy", vi);
        DateTimeFormatter wrong = DateTimeFormatter.ofPattern("dd/MM/YYYY", vi);    // Capital Y: "week year"
        for (int day = 27; day <= 31; day++) {
            LocalDate d = LocalDate.of(2026, 12, day);
            System.out.println(d.getDayOfWeek() + "  yyyy: " + d.format(correct) + "   YYYY: " + d.format(wrong));
        }

        DateTimeFormatter vnTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        LocalDateTime imported = LocalDateTime.parse("14/12/2026 14:05", vnTime);      // typed by the cashier, Vietnam time
        System.out.println("read as:             " + imported);
        System.out.println("to Instant:          " + imported.atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant());

        System.out.println("31/02 (default):     " + LocalDate.parse("31/02/2026", correct));
        DateTimeFormatter strict = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
        try {
            LocalDate.parse("31/02/2026", strict);
        } catch (DateTimeParseException e) {
            System.out.println("31/02 (STRICT):      " + e.getMessage());
        }
    }
}
