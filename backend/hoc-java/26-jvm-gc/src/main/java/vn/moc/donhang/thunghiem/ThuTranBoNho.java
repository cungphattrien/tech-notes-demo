package vn.moc.donhang.thunghiem;

import vn.moc.donhang.Order;
import vn.moc.donhang.SoDonTrongNgay;
import vn.moc.donhang.ThucDon;

// Quán mở cửa "mãi mãi", sổ đơn không bao giờ xóa đơn cũ. Chạy với -Xmx64m để thấy kết cục nhanh.
public class ThuTranBoNho {

    public static void main(String[] args) {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        SoDonTrongNgay so = new SoDonTrongNgay();
        Runtime rt = Runtime.getRuntime();
        for (long i = 1; ; i++) {
            Order don = new Order("Khách " + i);
            don.themMon(thucDon.goi("ca-phe-sua"), 1);
            so.nhan(don);
            if (i % 50_000 == 0) {
                System.out.printf("%,d đơn trong sổ, heap đang dùng %d MB%n", i, (rt.totalMemory() - rt.freeMemory()) / 1024 / 1024);
            }
        }
    }
}
