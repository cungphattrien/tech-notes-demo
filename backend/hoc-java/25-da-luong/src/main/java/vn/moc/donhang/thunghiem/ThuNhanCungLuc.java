package vn.moc.donhang.thunghiem;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import vn.moc.donhang.Order;
import vn.moc.donhang.SoDonTrongNgay;

// Quầy và trang đặt món cùng đưa 10.000 đơn vào sổ. Mong đợi 20.000 đơn, mã từ 1 tới 20.000.
public class ThuNhanCungLuc {

    // Phần "nhận đơn" của sổ đơn bài trước, chưa có synchronized.
    static class SoDonKhongKhoa {
        final Map<Long, Order> theoMa = new LinkedHashMap<>();
        final Deque<Long> choPhaChe = new ArrayDeque<>();
        long maTiepTheo = 1;

        long nhan(Order don) {
            long ma = maTiepTheo++;
            theoMa.put(ma, don);
            choPhaChe.addLast(ma);
            return ma;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        for (int lan = 1; lan <= 3; lan++) {
            SoDonKhongKhoa so = new SoDonKhongKhoa();
            String loi = chay(so::nhan);
            System.out.println("không khóa, lần " + lan + ": " + so.theoMa.size() + " đơn trong sổ, mã tiếp theo "
                    + so.maTiepTheo + ", hàng chờ " + so.choPhaChe.size() + loi);
        }
        SoDonTrongNgay so = new SoDonTrongNgay();
        String loi = chay(so::nhan);
        System.out.println("SoDonTrongNgay (synchronized): " + so.soDon() + " đơn, hàng chờ " + so.soDonChoPha() + loi);
    }

    interface Nhan {
        long nhan(Order don);
    }

    static String chay(Nhan so) throws InterruptedException {
        String[] loi = {""};
        Runnable viec = () -> {
            try {
                for (int i = 0; i < 10_000; i++) {
                    so.nhan(new Order("Khách " + i));
                }
            } catch (RuntimeException e) {
                loi[0] = ", lỗi: " + e;
            }
        };
        Thread quay = new Thread(viec);
        Thread web = new Thread(viec);
        quay.start();
        web.start();
        quay.join();
        web.join();
        return loi[0];
    }
}
