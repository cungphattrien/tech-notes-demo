package vn.moc.donhang.thunghiem;

import java.util.List;
import vn.moc.donhang.Order;
import vn.moc.donhang.SoDonTrongNgay;
import vn.moc.donhang.ThucDon;

// Cùng vòng lặp, nhưng mỗi 50.000 đơn (một "ngày") thì chốt sổ: lấy các đơn ra (ngoài đời: lưu file, làm báo cáo),
// rồi sổ không còn giữ chúng nữa. Chạy 1.000.000 đơn với -Xmx64m.
public class ThuChotSo {

    public static void main(String[] args) {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        SoDonTrongNgay so = new SoDonTrongNgay();
        Runtime rt = Runtime.getRuntime();
        long doanhThu = 0;
        for (long i = 1; i <= 1_000_000; i++) {
            Order don = new Order("Khách " + i);
            don.themMon(thucDon.goi("ca-phe-sua"), 1);
            so.nhan(don);
            if (i % 50_000 == 0) {
                List<Order> caNgay = so.chotNgay();
                doanhThu += caNgay.stream().mapToLong(Order::phaiTra).sum();
                if (i % 200_000 == 0) {
                    System.out.printf("%,d đơn đã xử lý, heap đang dùng %d MB%n", i, (rt.totalMemory() - rt.freeMemory()) / 1024 / 1024);
                }
            }
        }
        System.out.printf("xong 1.000.000 đơn, tổng %,d đồng%n", doanhThu);
    }
}
