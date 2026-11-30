package vn.moc.donhang.thunghiem;

import java.util.HashSet;
import java.util.Set;
import vn.moc.donhang.ComboBanChay;
import vn.moc.donhang.MonBanChay;

// Record: những gì Java tự sinh, compact constructor, và cái bẫy thành phần là collection sửa được.
public class ThuRecord {

    // Record "ngây thơ": không chép Set khi tạo.
    record ComboKhongChep(Set<String> mon, int soDon) {
    }

    public static void main(String[] args) {
        MonBanChay a = new MonBanChay("Trà đào", 3);
        MonBanChay b = new MonBanChay("Trà đào", 3);
        System.out.println("toString: " + a);
        System.out.println("a.equals(b): " + a.equals(b) + ", cùng hashCode: " + (a.hashCode() == b.hashCode())
                + ", a == b: " + (a == b));
        System.out.println("Đọc: " + a.ten() + " bán " + a.soLuong());
        try {
            new MonBanChay("Trà đào", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("new MonBanChay(\"Trà đào\", 0): " + e.getMessage());
        }

        Set<String> mon = new HashSet<>(Set.of("Trà đào", "Bánh mì que"));
        ComboKhongChep khongChep = new ComboKhongChep(mon, 2);
        ComboBanChay coChep = new ComboBanChay(mon, 2);
        Set<ComboKhongChep> daThongKe = new HashSet<>(Set.of(khongChep));

        mon.add("Cà phê sữa");      // code khác sửa Set gốc sau khi đã tạo record
        System.out.println("Không chép: " + khongChep + ", vẫn tìm thấy trong HashSet: " + daThongKe.contains(khongChep));
        System.out.println("Có chép:    " + coChep);
        try {
            coChep.mon().add("Bạc xỉu");
        } catch (UnsupportedOperationException e) {
            System.out.println("coChep.mon().add(...): " + e.getClass().getSimpleName());
        }
    }
}
