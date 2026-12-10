package vn.moc.redis;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/** Gọi Redis từ Java bằng StringRedisTemplate, rồi cho 100 khách cùng mua 10 cái bánh. Chỉ chạy với profile "thu". */
@Component
@Profile("thu")
class KichBan implements ApplicationRunner {

    private static final String KHO = "banh-flan:ton";
    private static final int SO_BANH = 10;
    private static final int SO_KHACH = 100;

    private final StringRedisTemplate redis;

    KichBan(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("=== 1. SET và GET từ Java, có thời gian sống 2 giây ===");
        redis.opsForValue().set("gio-hang:lan", "2 ly cà phê sữa", Duration.ofSeconds(2));
        System.out.println("ngay sau khi SET : " + redis.opsForValue().get("gio-hang:lan"));
        System.out.println("TTL còn lại (giây): " + redis.getExpire("gio-hang:lan"));
        Thread.sleep(2500);
        System.out.println("sau 2,5 giây     : " + redis.opsForValue().get("gio-hang:lan"));
        System.out.println();

        System.out.printf("=== 2. %d khách cùng mua 1 cái, kho có %d cái (3 vòng sau một vòng khởi động) ===%n", SO_KHACH, SO_BANH);
        System.out.printf("%-34s %10s %9s %8s %9s%n", "Cách", "thành công", "hết hàng", "tồn cuối", "thời gian");
        chay("đọc rồi ghi (GET, SET)", this::muaDocRoiGhi);   // vòng khởi động, không in
        chay("DECR", this::muaBangDecr);
        for (int vong = 1; vong <= 3; vong++) {
            System.out.println(chay("đọc rồi ghi (GET, SET) (" + vong + ")", this::muaDocRoiGhi));
            System.out.println(chay("DECR (" + vong + ")", this::muaBangDecr));
        }
    }

    /** Đọc tồn kho, nếu còn thì ghi lại số đã trừ: đúng kiểu "đọc, tính trong Java, ghi" mà bài trước đã cho thấy bán lố. */
    private boolean muaDocRoiGhi() {
        int con = Integer.parseInt(redis.opsForValue().get(KHO));
        if (con <= 0) return false;
        redis.opsForValue().set(KHO, String.valueOf(con - 1));
        return true;
    }

    /** DECR trừ một và trả về số còn lại, trong một lệnh duy nhất. Nếu âm thì hoàn lại. */
    private boolean muaBangDecr() {
        Long conLai = redis.opsForValue().decrement(KHO);
        if (conLai != null && conLai >= 0) return true;
        redis.opsForValue().increment(KHO);   // đã trừ quá tay, trả lại
        return false;
    }

    private String chay(String ten, java.util.function.Supplier<Boolean> mua) throws Exception {
        redis.opsForValue().set(KHO, String.valueOf(SO_BANH));
        ExecutorService pool = Executors.newFixedThreadPool(SO_KHACH);
        CountDownLatch xuatPhat = new CountDownLatch(1);
        List<Future<Boolean>> viec = new ArrayList<>();
        for (int i = 0; i < SO_KHACH; i++) {
            viec.add(pool.submit(() -> {
                xuatPhat.await();   // cả 100 luồng cùng chờ rồi cùng chạy
                return mua.get();
            }));
        }
        long batDau = System.nanoTime();
        xuatPhat.countDown();
        int thanhCong = 0;
        for (Future<Boolean> f : viec) if (f.get()) thanhCong++;
        long ms = (System.nanoTime() - batDau) / 1_000_000;
        pool.shutdown();
        String tonCuoi = redis.opsForValue().get(KHO);
        return String.format("%-34s %10d %9d %8s %6d ms", ten, thanhCong, SO_KHACH - thanhCong, tonCuoi, ms);
    }
}
