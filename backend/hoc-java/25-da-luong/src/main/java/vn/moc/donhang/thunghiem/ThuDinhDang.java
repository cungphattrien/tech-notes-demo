package vn.moc.donhang.thunghiem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

// Định dạng và đọc ngày giờ kiểu Việt Nam: dd/MM/yyyy HH:mm. Hai cái bẫy: YYYY và ngày 31/02.
public class ThuDinhDang {

    public static void main(String[] args) {
        Locale vi = Locale.of("vi", "VN");
        DateTimeFormatter dung = DateTimeFormatter.ofPattern("dd/MM/yyyy", vi);
        DateTimeFormatter sai = DateTimeFormatter.ofPattern("dd/MM/YYYY", vi);    // Y hoa: "năm của tuần"
        for (int ngay = 27; ngay <= 31; ngay++) {
            LocalDate d = LocalDate.of(2026, 12, ngay);
            System.out.println(d.getDayOfWeek() + "  yyyy: " + d.format(dung) + "   YYYY: " + d.format(sai));
        }

        DateTimeFormatter gioVn = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        LocalDateTime nhap = LocalDateTime.parse("14/12/2026 14:05", gioVn);      // thu ngân gõ, giờ Việt Nam
        System.out.println("đọc được:            " + nhap);
        System.out.println("thành Instant:       " + nhap.atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant());

        System.out.println("31/02 (mặc định):    " + LocalDate.parse("31/02/2026", dung));
        DateTimeFormatter chatChe = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
        try {
            LocalDate.parse("31/02/2026", chatChe);
        } catch (DateTimeParseException e) {
            System.out.println("31/02 (STRICT):      " + e.getMessage());
        }
    }
}
