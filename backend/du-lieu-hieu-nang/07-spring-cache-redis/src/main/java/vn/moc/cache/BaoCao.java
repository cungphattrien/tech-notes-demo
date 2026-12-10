package vn.moc.cache;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Báo cáo "top 3 món theo tháng": truy vấn thật trên 2 triệu đơn, và các cách đặt cache lên trên nó. */
@Service
public class BaoCao {

    private final JdbcClient jdbc;

    /** Đếm số lần truy vấn thật sự chạy xuống PostgreSQL. */
    private final AtomicInteger soLanTruyVan = new AtomicInteger();

    /** Đọc bộ đếm qua phương thức (không đọc trực tiếp trường): bean này là proxy vì có @Cacheable, trường của proxy không phải trường của đối tượng gốc. */
    public int lanTruyVan() {
        return soLanTruyVan.get();
    }

    BaoCao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Không cache: luôn chạy truy vấn. */
    TopMon khongCache(String thang) {
        return truyVan(thang);
    }

    /** Cache bình thường, sống 60 giây. Key là tham số thang, ví dụ "2026-06". */
    @Cacheable(cacheNames = "top-mon", key = "#thang")
    public TopMon topMon(String thang) {
        return truyVan(thang);
    }

    /** Cache hết hạn sau 2 giây, không khóa: nhiều luồng cùng thấy cache trống thì cùng chạy truy vấn. */
    @Cacheable(cacheNames = "top-mon-nhanh", key = "#thang")
    public TopMon topMonHetHanNhanh(String thang) {
        return truyVan(thang);
    }

    /** Như trên nhưng sync = true: chỉ một luồng chạy truy vấn, các luồng khác chờ kết quả của nó. */
    @Cacheable(cacheNames = "top-mon-sync", key = "#thang", sync = true)
    public TopMon topMonSync(String thang) {
        return truyVan(thang);
    }

    /** Như topMonSync nhưng dùng cache manager có khóa (writer có khóa của Spring Data Redis). */
    @Cacheable(cacheNames = "top-mon-sync-khoa", cacheManager = "cacheManagerKhoa", key = "#thang", sync = true)
    public TopMon topMonSyncKhoa(String thang) {
        return truyVan(thang);
    }

    /** Cache được làm mới định kỳ trước khi hết hạn: người dùng chỉ đọc, không bao giờ phải chờ truy vấn. */
    @Cacheable(cacheNames = "top-mon-lam-moi", key = "#thang")
    public TopMon topMonLamMoi(String thang) {
        return truyVan(thang);
    }

    /** @CachePut luôn chạy truy vấn rồi ghi kết quả đè vào cache (đặt lại thời gian sống). Dùng để làm mới trước khi hết hạn. */
    @CachePut(cacheNames = "top-mon-lam-moi", key = "#thang")
    public TopMon lamMoi(String thang) {
        return truyVan(thang);
    }

    /** Gọi một phương thức có @Cacheable từ chính class này: cache KHÔNG chạy, vì lời gọi không đi qua proxy của Spring. */
    TopMon goiTuBenTrong(String thang) {
        return topMon(thang);
    }

    /** Xóa kết quả đã cache của một tháng (dùng khi dữ liệu gốc đổi). */
    @CacheEvict(cacheNames = "top-mon", key = "#thang")
    public void xoaCache(String thang) {
    }

    private TopMon truyVan(String thang) {
        soLanTruyVan.incrementAndGet();
        LocalDate tu = LocalDate.parse(thang + "-01");
        List<TopMon.MonBan> ds = jdbc.sql("""
                        SELECT m.name AS ten, sum(l.quantity) AS so_ly
                        FROM orders o
                        JOIN order_lines l ON l.order_id = o.id
                        JOIN menu_items m ON m.id = l.menu_item_id
                        WHERE o.created_at >= :tu AND o.created_at < :den AND o.status <> 'CANCELLED'
                        GROUP BY m.name
                        ORDER BY so_ly DESC, m.name
                        LIMIT 3""")
                .param("tu", tu.atStartOfDay())
                .param("den", tu.plusMonths(1).atStartOfDay())
                .query((rs, i) -> new TopMon.MonBan(rs.getString("ten"), rs.getLong("so_ly")))
                .list();
        return new TopMon(thang, new ArrayList<>(ds));
    }
}
