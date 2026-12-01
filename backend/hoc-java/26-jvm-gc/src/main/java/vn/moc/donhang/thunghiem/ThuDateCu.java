package vn.moc.donhang.thunghiem;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

// java.util.Date và Calendar (trước Java 8): năm tính từ 1900, tháng tính từ 0, và đối tượng sửa được.
public class ThuDateCu {

    @SuppressWarnings("deprecation")
    public static void main(String[] args) {
        SimpleDateFormat dinhDang = new SimpleDateFormat("dd/MM/yyyy");
        dinhDang.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));

        Date d = new Date(2026, 12, 14);                 // tưởng là 14/12/2026
        System.out.println("new Date(2026, 12, 14):       " + dinhDang.format(d));

        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        c.clear();
        c.set(2026, 12, 14);                             // tháng 12 ở đây là... tháng thứ 13
        System.out.println("Calendar.set(2026, 12, 14):   " + dinhDang.format(c.getTime()));

        Date datLuc = c.getTime();
        Date banSao = datLuc;                            // chỉ chép tham chiếu
        banSao.setTime(0);                               // ai đó "sửa bản sao"
        System.out.println("giờ đặt sau khi sửa bản sao:  " + dinhDang.format(datLuc));
    }
}
