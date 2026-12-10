package vn.moc.gioihan;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/** Ba thí nghiệm về thuật toán giới hạn tốc độ. Chỉ chạy với profile "thu". */
@Component
@Profile("thu")
class KichBan implements ApplicationRunner {

    private final StringRedisTemplate redis;

    KichBan(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        redis.getConnectionFactory().getConnection().serverCommands().flushAll();

        System.out.println("=== 1. 100 luồng cùng gọi một lúc, giới hạn 10 request mỗi 60 giây (3 vòng mỗi cách) ===");
        System.out.printf("%-30s %12s %10s%n", "Cách (vòng)", "được qua", "bị chặn");
        for (int vong = 1; vong <= 3; vong++) {
            System.out.println(dongDongThoi("đọc rồi tăng (sai) (" + vong + ")", new DocRoiGhiSai(redis, 10)));
            System.out.println(dongDongThoi("cửa sổ cố định, INCR (" + vong + ")", new CuaSoCoDinh(redis, 10, 60_000)));
            System.out.println(dongDongThoi("cửa sổ trượt, Lua (" + vong + ")", new CuaSoTruot(redis, 10, 60_000)));
        }
        System.out.println();

        System.out.println("=== 2. Ranh giới giữa hai khúc: giới hạn 5 request mỗi 2 giây; gửi 5 request ngay trước ranh giới và 5 ngay sau ===");
        System.out.println(ranhGioi("cửa sổ cố định", new CuaSoCoDinh(redis, 5, 2000)));
        System.out.println(ranhGioi("cửa sổ trượt", new CuaSoTruot(redis, 5, 2000)));
        System.out.println();

        System.out.println("=== 3. Thời gian mỗi lần hỏi (2.000 lần gọi tuần tự, luôn được qua) ===");
        System.out.println(doThoiGian("cửa sổ cố định (INCR + EXPIRE)", new CuaSoCoDinh(redis, 1_000_000, 60_000)));
        System.out.println(doThoiGian("cửa sổ trượt (Lua)", new CuaSoTruot(redis, 1_000_000, 60_000)));
    }

    /** 100 luồng cùng gọi thu() với đúng một khóa, đếm số được qua. */
    private String dongDongThoi(String ten, GioiHan gioiHan) throws Exception {
        String khoa = "vong-" + UUID.randomUUID();
        ExecutorService pool = Executors.newFixedThreadPool(100);
        CountDownLatch xuatPhat = new CountDownLatch(1);
        List<Future<Boolean>> viec = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            viec.add(pool.submit(() -> {
                xuatPhat.await();
                return gioiHan.thu(khoa).choPhep();
            }));
        }
        xuatPhat.countDown();
        int duoc = 0;
        try {
            for (Future<Boolean> f : viec) if (f.get()) duoc++;
        } finally {
            pool.shutdown();
        }
        return String.format("%-30s %12d %10d", ten, duoc, 100 - duoc);
    }

    /** Chờ tới 100 ms trước ranh giới của khúc (theo đồng hồ), gửi 5 request, chờ qua ranh giới, gửi 5 request nữa. */
    private String ranhGioi(String ten, GioiHan gioiHan) throws Exception {
        long cua = 2000;
        long cho = cua - (System.currentTimeMillis() % cua) - 100;
        if (cho < 0) cho += cua;
        Thread.sleep(cho);
        String khoa = "ranh-" + UUID.randomUUID();
        long batDau = System.currentTimeMillis();
        int truoc = demDuoc(gioiHan, khoa, 5);
        Thread.sleep(200);
        int sau = demDuoc(gioiHan, khoa, 5);
        long troi = System.currentTimeMillis() - batDau;
        return String.format("%-18s 5 request trước ranh giới: được %d; 5 request sau ranh giới: được %d; tổng trong %d ms: %d", ten, truoc, sau, troi, truoc + sau);
    }

    private int demDuoc(GioiHan gioiHan, String khoa, int soLan) {
        int duoc = 0;
        for (int i = 0; i < soLan; i++) if (gioiHan.thu(khoa).choPhep()) duoc++;
        return duoc;
    }

    private String doThoiGian(String ten, GioiHan gioiHan) {
        String khoa = "tg-" + UUID.randomUUID();
        for (int i = 0; i < 300; i++) gioiHan.thu(khoa);      // khởi động
        Function<Integer, Long> chay = n -> {
            long t0 = System.nanoTime();
            for (int i = 0; i < n; i++) gioiHan.thu(khoa);
            return (System.nanoTime() - t0) / 1000;
        };
        long us = chay.apply(2000);
        return String.format("%-34s %7.0f micro giây mỗi lần", ten, us / 2000.0);
    }
}
