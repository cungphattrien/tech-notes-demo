package vn.moc.cache;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/** Bốn thí nghiệm về cache cho báo cáo top món. Chỉ chạy với profile "thu". */
@Component
@Profile("thu")
class KichBan implements ApplicationRunner {

    private final BaoCao baoCao;
    private final CacheManager cacheManager;
    private final CacheManager cacheManagerKhoa;
    private final StringRedisTemplate redis;
    private final JdbcClient jdbc;

    KichBan(BaoCao baoCao, CacheManager cacheManager, @org.springframework.beans.factory.annotation.Qualifier("cacheManagerKhoa") CacheManager cacheManagerKhoa, StringRedisTemplate redis, JdbcClient jdbc) {
        this.baoCao = baoCao;
        this.cacheManager = cacheManager;
        this.cacheManagerKhoa = cacheManagerKhoa;
        this.redis = redis;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        jdbc.sql("DELETE FROM order_lines WHERE order_id IN (SELECT id FROM orders WHERE customer_name = 'Khách thử cache')").update();
        jdbc.sql("DELETE FROM orders WHERE customer_name = 'Khách thử cache'").update();
        for (String ten : new String[] {"top-mon", "top-mon-nhanh", "top-mon-sync", "top-mon-lam-moi"}) cacheManager.getCache(ten).clear();
        cacheManagerKhoa.getCache("top-mon-sync-khoa").clear();
        for (int i = 0; i < 3; i++) baoCao.khongCache("2026-03");   // khởi động JVM, kết nối và bộ nhớ đệm của PostgreSQL

        thiNghiem1MissVaHit();
        thiNghiem2DuLieuCu();
        thiNghiem3GoiTuBenTrong();
        thiNghiem4Stampede();
    }

    private void thiNghiem1MissVaHit() {
        System.out.println("=== 1. Báo cáo top 3 món tháng 6/2026: lần đầu và các lần sau ===");
        for (int lan = 1; lan <= 4; lan++) {
            int truoc = baoCao.lanTruyVan();
            long t0 = System.nanoTime();
            TopMon kq = baoCao.topMon("2026-06");
            double ms = (System.nanoTime() - t0) / 1e6;
            System.out.printf("lần %d: %7.1f ms, truy vấn PostgreSQL: %d lần, kết quả: %s%n",
                    lan, ms, baoCao.lanTruyVan() - truoc, kq.mon());
        }
        Set<String> khoa = redis.keys("top-mon*");
        System.out.println("khóa trong Redis: " + khoa);
        System.out.println("TTL còn lại của top-mon::2026-06: " + redis.getExpire("top-mon::2026-06") + " giây");
        System.out.println();
    }

    private void thiNghiem2DuLieuCu() {
        System.out.println("=== 2. Dữ liệu đổi nhưng cache chưa đổi ===");
        System.out.println("trước khi thêm đơn : " + baoCao.topMon("2026-06").mon());
        jdbc.sql("INSERT INTO orders (customer_name, status, created_at) SELECT 'Khách thử cache', 'DONE', TIMESTAMP '2026-06-15 10:00' FROM generate_series(1, 2000)").update();
        jdbc.sql("""
                INSERT INTO order_lines (order_id, menu_item_id, quantity, unit_price)
                SELECT o.id, m.id, 20, m.price FROM orders o, menu_items m
                WHERE o.customer_name = 'Khách thử cache' AND m.name = 'Trà đào'""").update();
        System.out.println("đã thêm 2.000 đơn, mỗi đơn 20 ly Trà đào (tháng 6)");
        System.out.println("đọc lại qua cache  : " + baoCao.topMon("2026-06").mon());
        baoCao.xoaCache("2026-06");
        System.out.println("sau @CacheEvict    : " + baoCao.topMon("2026-06").mon());
        jdbc.sql("DELETE FROM order_lines WHERE order_id IN (SELECT id FROM orders WHERE customer_name = 'Khách thử cache')").update();
        jdbc.sql("DELETE FROM orders WHERE customer_name = 'Khách thử cache'").update();
        baoCao.xoaCache("2026-06");
        System.out.println();
    }

    private void thiNghiem3GoiTuBenTrong() {
        System.out.println("=== 3. Gọi phương thức có @Cacheable từ chính class đó ===");
        for (int lan = 1; lan <= 2; lan++) {
            int truoc = baoCao.lanTruyVan();
            long t0 = System.nanoTime();
            baoCao.goiTuBenTrong("2026-07");
            double ms = (System.nanoTime() - t0) / 1e6;
            System.out.printf("lần %d: %7.1f ms, truy vấn PostgreSQL: %d lần%n", lan, ms, baoCao.lanTruyVan() - truoc);
        }
        System.out.println();
    }

    private void thiNghiem4Stampede() throws Exception {
        System.out.println("=== 4. Cache vừa hết hạn đúng lúc 100 người cùng hỏi (3 vòng mỗi cách; TTL của các cache này là 2 giây) ===");
        System.out.printf("%-34s %20s %10s%n", "Cách (vòng)", "truy vấn PostgreSQL", "thời gian");
        for (int vong = 1; vong <= 3; vong++) {
            System.out.println(stampede("không khóa (" + vong + ")", baoCao::topMonHetHanNhanh, "top-mon-nhanh", cacheManager, false));
            System.out.println(stampede("sync = true (" + vong + ")", baoCao::topMonSync, "top-mon-sync", cacheManager, false));
            System.out.println(stampede("sync = true + writer có khóa (" + vong + ")", baoCao::topMonSyncKhoa, "top-mon-sync-khoa", cacheManagerKhoa, false));
            System.out.println(stampede("làm mới trước khi hết hạn (" + vong + ")", baoCao::topMonLamMoi, "top-mon-lam-moi", cacheManager, true));
        }
    }

    /**
     * Nạp cache, chờ cho nó hết hạn (hoặc, với lamMoi = true, vừa chờ vừa làm mới mỗi giây bằng @CachePut), rồi cho 100 luồng
     * cùng hỏi. Trả về số truy vấn PostgreSQL phát sinh từ 100 yêu cầu đó và thời gian xong.
     */
    private String stampede(String ten, Function<String, TopMon> goi, String tenCache, CacheManager manager, boolean lamMoi) throws Exception {
        manager.getCache(tenCache).clear();
        goi.apply("2026-06");                 // nạp cache
        if (lamMoi) {
            for (int i = 0; i < 3; i++) {     // 3 lần mỗi giây một lần: cache không bao giờ hết hạn
                Thread.sleep(1000);
                baoCao.lamMoi("2026-06");
            }
        } else {
            Thread.sleep(2500);                // đợi cache hết hạn (TTL 2 giây)
        }
        int truoc = baoCao.lanTruyVan();
        ExecutorService pool = Executors.newFixedThreadPool(100);
        CountDownLatch xuatPhat = new CountDownLatch(1);
        List<Future<TopMon>> viec = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            viec.add(pool.submit(() -> {
                xuatPhat.await();
                return goi.apply("2026-06");
            }));
        }
        long t0 = System.nanoTime();
        xuatPhat.countDown();
        try {
            for (Future<TopMon> f : viec) f.get();
        } finally {
            pool.shutdown();
        }
        long ms = (System.nanoTime() - t0) / 1_000_000;
        return String.format("%-34s %20d %7d ms", ten, baoCao.lanTruyVan() - truoc, ms);
    }
}
