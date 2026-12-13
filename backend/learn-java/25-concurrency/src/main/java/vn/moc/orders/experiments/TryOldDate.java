package vn.moc.orders.experiments;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

// java.util.Date and Calendar (before Java 8): the year counts from 1900, the month counts from 0, and the objects can be modified.
public class TryOldDate {

    @SuppressWarnings("deprecation")
    public static void main(String[] args) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        dateFormat.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));

        Date d = new Date(2026, 12, 14);                 // you would think it is 14/12/2026
        System.out.println("new Date(2026, 12, 14):       " + dateFormat.format(d));

        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        c.clear();
        c.set(2026, 12, 14);                             // month 12 here is... the 13th month
        System.out.println("Calendar.set(2026, 12, 14):   " + dateFormat.format(c.getTime()));

        Date placedAt = c.getTime();
        Date copyRef = placedAt;                            // only copies the reference
        copyRef.setTime(0);                               // someone "changes the copy"
        System.out.println("placed time after changing the copy:  " + dateFormat.format(placedAt));
    }
}
