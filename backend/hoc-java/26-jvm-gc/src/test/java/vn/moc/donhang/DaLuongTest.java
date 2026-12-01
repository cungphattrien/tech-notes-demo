package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

// Nhiều luồng cùng dùng sổ đơn và kho. Test đa luồng không chứng minh được "không bao giờ lỗi" (lỗi có thể
// hiếm), nhưng với 8 luồng xuất phát cùng lúc, bản thiếu synchronized gần như chắc chắn đỏ (xem bài đa luồng).
class DaLuongTest {

    // Chạy cùng một việc trên 8 luồng, thả cả 8 cùng lúc, trả về kết quả của từng luồng.
    static <T> List<T> chay8Luong(Callable<T> viec) throws Exception {
        CountDownLatch xuatPhat = new CountDownLatch(1);
        List<Callable<T>> ds = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            ds.add(() -> {
                xuatPhat.await();
                return viec.call();
            });
        }
        try (ExecutorService nhom = Executors.newFixedThreadPool(8)) {
            List<Future<T>> tuongLai = new ArrayList<>();
            for (Callable<T> c : ds) {
                tuongLai.add(nhom.submit(c));
            }
            xuatPhat.countDown();
            List<T> ketQua = new ArrayList<>();
            for (Future<T> f : tuongLai) {
                ketQua.add(f.get());           // ném lại exception nếu luồng đó lỗi
            }
            return ketQua;
        }
    }

    @Test
    void tamLuongNhanDonKhongMatDonKhongTrungMa() throws Exception {
        SoDonTrongNgay so = new SoDonTrongNgay();

        chay8Luong(() -> {
            for (int i = 0; i < 2_500; i++) {
                so.nhan(new Order("Khách " + i));
            }
            return null;
        });

        assertEquals(20_000, so.soDon());
        assertEquals(20_000, so.soDonChoPha());
        Set<Long> ma = new HashSet<>();
        Optional<Long> tiep;
        while ((tiep = so.phaTiep()).isPresent()) {
            ma.add(tiep.get());
        }
        assertEquals(20_000, ma.size());       // không mã nào bị cấp hai lần
    }

    @Test
    void tonKhoKhongBanLo() throws Exception {
        TonKho kho = new TonKho();
        kho.nhap("banh-chuoi", 50);

        List<Integer> layDuoc = chay8Luong(() -> {
            int dem = 0;
            for (int i = 0; i < 100; i++) {
                if (kho.layMot("banh-chuoi")) {
                    dem++;
                }
            }
            return dem;
        });

        assertEquals(50, layDuoc.stream().mapToInt(Integer::intValue).sum());   // 800 lần thử, đúng 50 lần được
        assertEquals(0, kho.con("banh-chuoi"));
    }

    @Test
    void monKhongNhapKhoThiKhongLayDuoc() {
        assertFalse(new TonKho().layMot("tra-sua"));
    }
}
