package vn.moc.donhang.thunghiem;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

// Còn đúng 1 ly trà đào mùa. Quầy và trang đặt món bấm "đặt" cùng lúc. Lặp lại nhiều lần, đếm số lần bán lố
// (cả hai khách đều được báo "đặt thành công" cho một ly duy nhất).
public class ThuBanLo {

    // Kho chưa khóa. viecGiuaChung: thời gian giữa lúc kiểm "còn không" và lúc trừ đi một
    // (ngoài đời là ghi đơn vào database, gọi mạng...). 0 ms là kho y hệt TonKho, chỉ thiếu synchronized.
    static class KhoKhongKhoa {
        final Map<String, Integer> conLai = new HashMap<>();
        final long viecGiuaChungMs;

        KhoKhongKhoa(long viecGiuaChungMs) {
            this.viecGiuaChungMs = viecGiuaChungMs;
            conLai.put("tra-dao-mua", 1);
        }

        boolean layMot(String ma) {
            int con = conLai.getOrDefault(ma, 0);
            if (con <= 0) {
                return false;
            }
            ngu(viecGiuaChungMs);
            conLai.put(ma, con - 1);
            return true;
        }
    }

    // Cùng việc giữa chừng, nhưng cả method là synchronized: bước kiểm và bước trừ không bị chen ngang.
    static class KhoCoKhoa extends KhoKhongKhoa {
        KhoCoKhoa(long viecGiuaChungMs) {
            super(viecGiuaChungMs);
        }

        @Override
        synchronized boolean layMot(String ma) {
            return super.layMot(ma);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("không khóa, không có việc giữa chừng: bán lố " + thu(() -> new KhoKhongKhoa(0), 10_000) + "/10000 lần");
        System.out.println("không khóa, việc giữa chừng 1 ms:     bán lố " + thu(() -> new KhoKhongKhoa(1), 1_000) + "/1000 lần");
        System.out.println("synchronized, việc giữa chừng 1 ms:   bán lố " + thu(() -> new KhoCoKhoa(1), 1_000) + "/1000 lần");
    }

    interface TaoKho {
        KhoKhongKhoa tao();
    }

    static int thu(TaoKho taoKho, int soLan) throws InterruptedException {
        int banLo = 0;
        for (int lan = 0; lan < soLan; lan++) {
            KhoKhongKhoa kho = taoKho.tao();
            CountDownLatch xuatPhat = new CountDownLatch(1);   // giữ hai luồng lại, rồi thả cùng lúc
            boolean[] duoc = new boolean[2];
            Thread quay = new Thread(() -> {
                cho(xuatPhat);
                duoc[0] = kho.layMot("tra-dao-mua");
            });
            Thread web = new Thread(() -> {
                cho(xuatPhat);
                duoc[1] = kho.layMot("tra-dao-mua");
            });
            quay.start();
            web.start();
            xuatPhat.countDown();
            quay.join();
            web.join();
            if (duoc[0] && duoc[1]) {
                banLo++;
            }
        }
        return banLo;
    }

    static void cho(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void ngu(long ms) {
        if (ms == 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
