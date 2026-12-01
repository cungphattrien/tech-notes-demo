package vn.moc.donhang.thunghiem;

import vn.moc.donhang.Order;
import vn.moc.donhang.SoDonTrongNgay;
import vn.moc.donhang.ThucDon;

// Đưa 200.000 đơn vào sổ rồi đứng yên 60 giây, để kịp dùng jcmd xem heap đang chứa gì.
public class ThuGiuBoNho {

    public static void main(String[] args) throws InterruptedException {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        SoDonTrongNgay so = new SoDonTrongNgay();
        for (int i = 1; i <= 200_000; i++) {
            Order don = new Order("Khách " + i);
            don.themMon(thucDon.goi("ca-phe-sua"), 1);
            so.nhan(don);
        }
        System.out.println("đã có " + so.soDon() + " đơn, PID " + ProcessHandle.current().pid() + ", chờ 60 giây");
        Thread.sleep(60_000);
    }
}
