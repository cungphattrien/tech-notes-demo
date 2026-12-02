package vn.moc.hikari;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Năm thí nghiệm về HikariCP. Chỉ chạy với profile "thu". Mỗi thí nghiệm tự tạo pool riêng để đổi cấu hình cho dễ. */
@Component
@Profile("thu")
class PhongThiNghiem implements ApplicationRunner {

    /** Truy vấn nặng CPU của database: đếm các số chia hết cho 7 trong 600.000 số. */
    private static final String SQL_NANG_CPU = "SELECT count(*) FROM generate_series(1, 600000) g WHERE g % 7 = 0";
    /** Truy vấn chủ yếu là chờ, không tốn CPU (giống chờ một khóa hay một ổ đĩa chậm). */
    private static final String SQL_CHO = "SELECT pg_sleep(0.02)";

    private final DataSource macDinh;
    private final String url;
    private final String user;
    private final String password;

    PhongThiNghiem(DataSource macDinh,
                   @Value("${spring.datasource.url}") String url,
                   @Value("${spring.datasource.username}") String user,
                   @Value("${spring.datasource.password}") String password) {
        this.macDinh = macDinh;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        thiNghiem1CauHinhMacDinh();
        thiNghiem2KichThuocPool();
        thiNghiem3HetKetNoi();
        thiNghiem4RoKetNoi();
        thiNghiem5VuotMaxConnections();
    }

    // 1. Spring Boot tạo sẵn pool với cấu hình mặc định nào?
    private void thiNghiem1CauHinhMacDinh() throws Exception {
        System.out.println("=== 1. Cấu hình mặc định của pool do Spring Boot tạo ===");
        HikariDataSource ds = (HikariDataSource) macDinh;
        System.out.println("loại pool          : " + ds.getClass().getSimpleName());
        System.out.println("maximumPoolSize    : " + ds.getMaximumPoolSize());
        System.out.println("minimumIdle        : " + ds.getMinimumIdle() + "  (-1: không đặt, pool giữ đủ maximumPoolSize kết nối)");
        System.out.println("connectionTimeout  : " + ds.getConnectionTimeout() + " ms");
        System.out.println("idleTimeout        : " + ds.getIdleTimeout() + " ms");
        System.out.println("maxLifetime        : " + ds.getMaxLifetime() + " ms");
        try (Connection c = ds.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SHOW max_connections")) {
            rs.next();
            System.out.println("max_connections của PostgreSQL: " + rs.getString(1));
        }
        System.out.println();
    }

    // 2. Pool lớn hơn có luôn nhanh hơn không?
    private void thiNghiem2KichThuocPool() throws Exception {
        System.out.println("=== 2. 400 truy vấn, 100 luồng gọi cùng lúc, đổi kích thước pool ===");
        int[] kichThuoc = {1, 2, 4, 8, 16, 32, 64};
        for (String[] loai : new String[][] {{"nặng CPU", SQL_NANG_CPU}, {"chủ yếu là chờ (20 ms)", SQL_CHO}}) {
            try (HikariDataSource khoiDong = tao(8, 5000, 0)) {   // vòng khởi động, không in
                chay(khoiDong, 100, 100, loai[1]);
            }
            System.out.println("-- Truy vấn " + loai[0]);
            System.out.printf("%-10s %12s %16s%n", "pool", "thời gian", "truy vấn mỗi giây");
            for (int k : kichThuoc) {
                try (HikariDataSource ds = tao(k, 30000, 0)) {
                    doiPoolDay(ds, k);   // pool mở kết nối từng cái một, đợi nó đầy rồi mới đo
                    Ket ket = chay(ds, 400, 100, loai[1]);
                    System.out.printf("%-10d %9d ms %16.0f%n", k, ket.ms, 400 * 1000.0 / ket.ms);
                }
            }
        }
        System.out.println();
    }

    // 3. Khi pool hết kết nối, người đến sau chờ rồi báo lỗi gì?
    private void thiNghiem3HetKetNoi() throws Exception {
        System.out.println("=== 3. Pool 2 kết nối, connectionTimeout 500 ms, 10 yêu cầu mỗi yêu cầu giữ kết nối 300 ms ===");
        try (HikariDataSource ds = tao(2, 500, 0)) {
            doiPoolDay(ds, 2);
            Ket ket = chay(ds, 10, 10, "SELECT pg_sleep(0.3)");
            System.out.println("thành công: " + ket.thanhCong + ", lỗi: " + ket.loi);
            System.out.println("thông báo lỗi: " + ket.loiMau);
        }
        System.out.println();
    }

    // 4. Giữ kết nối quá lâu: leakDetectionThreshold nói gì?
    private void thiNghiem4RoKetNoi() throws Exception {
        System.out.println("=== 4. Giữ một kết nối 3 giây trong khi leakDetectionThreshold là 2 giây ===");
        try (HikariDataSource ds = tao(2, 5000, 2000)) {
            try (Connection c = ds.getConnection()) {
                Thread.sleep(3000);   // giả vờ gọi một dịch vụ ngoài chậm trong lúc đang giữ kết nối
            }
        }
        System.out.println();
    }

    // 5. Pool lớn hơn số kết nối PostgreSQL cho phép
    private void thiNghiem5VuotMaxConnections() throws Exception {
        System.out.println("=== 5. Pool 150 kết nối, 150 yêu cầu cùng giữ kết nối 1 giây, PostgreSQL cho 100 ===");
        try (HikariDataSource ds = tao(150, 3000, 0)) {
            Ket ket = chay(ds, 150, 150, "SELECT pg_sleep(1)");
            System.out.println("thành công: " + ket.thanhCong + ", lỗi: " + ket.loi);
            System.out.println("thông báo lỗi của HikariCP: " + ket.loiMau);
        }
        // Hikari chỉ báo "timed out". Mở kết nối bằng JDBC thuần để thấy PostgreSQL từ chối thế nào.
        List<Connection> giu = new ArrayList<>();
        String loi = null;
        for (int i = 0; i < 150 && loi == null; i++) {
            try {
                giu.add(java.sql.DriverManager.getConnection(url, user, password));
            } catch (Exception e) {
                loi = e.getMessage();
            }
        }
        System.out.println("JDBC thuần mở được " + giu.size() + " kết nối rồi bị từ chối: " + loi);
        for (Connection c : giu) c.close();
    }

    /** Đợi pool mở đủ số kết nối đã cấu hình (tối đa 20 giây). */
    private static void doiPoolDay(HikariDataSource ds, int soKetNoi) throws InterruptedException {
        long han = System.currentTimeMillis() + 20000;
        while (ds.getHikariPoolMXBean().getTotalConnections() < soKetNoi && System.currentTimeMillis() < han) {
            Thread.sleep(10);
        }
    }

    private HikariDataSource tao(int toiDa, long timeoutMs, long roKetNoiMs) {
        HikariConfig c = new HikariConfig();
        c.setJdbcUrl(url);
        c.setUsername(user);
        c.setPassword(password);
        c.setMaximumPoolSize(toiDa);
        c.setMinimumIdle(toiDa);
        c.setConnectionTimeout(timeoutMs);
        if (roKetNoiMs > 0) c.setLeakDetectionThreshold(roKetNoiMs);
        c.setPoolName("thu-" + toiDa);
        return new HikariDataSource(c);
    }

    private record Ket(long ms, int thanhCong, int loi, String loiMau) {}

    /** Chạy soViec truy vấn bằng soLuong luồng, mỗi truy vấn lấy một kết nối từ pool. */
    private Ket chay(HikariDataSource ds, int soViec, int soLuong, String sql) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(soLuong);
        CountDownLatch xuatPhat = new CountDownLatch(1);
        List<Future<String>> viec = new ArrayList<>();
        for (int i = 0; i < soViec; i++) {
            viec.add(pool.submit(() -> {
                xuatPhat.await();
                try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
                    s.execute(sql);
                    return null;
                } catch (Exception e) {
                    return e.getMessage();
                }
            }));
        }
        long batDau = System.nanoTime();
        xuatPhat.countDown();
        int thanhCong = 0, loi = 0;
        String loiMau = null;
        for (Future<String> f : viec) {
            String ketQua = f.get();
            if (ketQua == null) thanhCong++;
            else {
                loi++;
                if (loiMau == null) loiMau = ketQua.lines().findFirst().orElse(ketQua);
            }
        }
        long ms = (System.nanoTime() - batDau) / 1_000_000;
        pool.shutdown();
        return new Ket(ms, thanhCong, loi, loiMau);
    }
}
