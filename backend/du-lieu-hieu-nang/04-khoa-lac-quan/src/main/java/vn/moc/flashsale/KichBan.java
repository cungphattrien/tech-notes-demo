package vn.moc.flashsale;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/**
 * Cho 100 khách cùng đặt 1 cái bánh flan, thử từng cách bán, in kết quả. Chỉ chạy với profile "thu".
 * Có một vòng khởi động không in (để JVM và Hibernate nóng máy), rồi mỗi kịch bản chạy 3 vòng.
 */
@Component
@Profile("thu")
class KichBan implements ApplicationRunner {

    private static final int SO_KHACH = 100;
    private static final int SO_VONG = 3;

    private final BanHang banHang;
    private final JdbcClient jdbc;

    KichBan(BanHang banHang, JdbcClient jdbc) {
        this.banHang = banHang;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Map<String, Function<String, BanHang.KetQua>> cacBan = new LinkedHashMap<>();
        cacBan.put("1. không khóa", banHang::banKhongKhoa);
        cacBan.put("2. khóa bi quan", banHang::banKhoaBiQuan);
        cacBan.put("3. khóa lạc quan", banHang::banKhoaLacQuan);
        cacBan.put("4. UPDATE có điều kiện", banHang::banTruNguyenTu);

        for (var cach : cacBan.entrySet()) {   // vòng khởi động, không in
            chay(cach.getKey(), 10, cach.getValue());
        }
        for (int soBanh : new int[] {10, 100}) {
            System.out.printf("%n=== Kho có %d bánh, %d khách cùng đặt mỗi người 1 cái (pool kết nối Hikari mặc định: 10) ===%n", soBanh, SO_KHACH);
            System.out.printf("%-26s %10s %8s %8s %8s %8s %7s %10s%n",
                    "Cách (vòng)", "thành công", "hết hàng", "bỏ cuộc", "đơn ghi", "tồn cuối", "bán lố", "thời gian");
            for (int vong = 1; vong <= SO_VONG; vong++) {
                for (var cach : cacBan.entrySet()) {
                    System.out.println(chay(cach.getKey() + " (" + vong + ")", soBanh, cach.getValue()));
                }
            }
        }
    }

    /** Đưa kho về soBanh cái, cho 100 luồng cùng chạy một cách bán, rồi trả về một dòng kết quả. */
    private String chay(String ten, int soBanh, Function<String, BanHang.KetQua> cach) throws Exception {
        jdbc.sql("TRUNCATE don_hang").update();
        jdbc.sql("UPDATE ton_kho SET so_luong = :n, phien_ban = 0").param("n", soBanh).update();
        banHang.soLanThuLai.set(0);

        ExecutorService pool = Executors.newFixedThreadPool(SO_KHACH);
        CountDownLatch xuatPhat = new CountDownLatch(1);
        List<Future<BanHang.KetQua>> viec = new ArrayList<>();
        for (int i = 1; i <= SO_KHACH; i++) {
            String khach = "Khách " + i;
            viec.add(pool.submit(() -> {
                xuatPhat.await();   // cả 100 luồng cùng chờ rồi cùng chạy
                return cach.apply(khach);
            }));
        }
        long batDau = System.nanoTime();
        xuatPhat.countDown();
        int thanhCong = 0, hetHang = 0, boCuoc = 0;
        for (Future<BanHang.KetQua> f : viec) {
            switch (f.get()) {
                case THANH_CONG -> thanhCong++;
                case HET_HANG -> hetHang++;
                case BO_CUOC -> boCuoc++;
            }
        }
        long ms = (System.nanoTime() - batDau) / 1_000_000;
        pool.shutdown();

        int soDon = jdbc.sql("SELECT count(*) FROM don_hang").query(Integer.class).single();
        int tonCuoi = jdbc.sql("SELECT so_luong FROM ton_kho").query(Integer.class).single();
        String thuLai = ten.startsWith("3") ? "   (thử lại " + banHang.soLanThuLai.get() + " lần)" : "";
        return String.format("%-26s %10d %8d %8d %8d %8d %7d %7d ms%s",
                ten, thanhCong, hetHang, boCuoc, soDon, tonCuoi, Math.max(0, soDon - soBanh), ms, thuLai);
    }
}
