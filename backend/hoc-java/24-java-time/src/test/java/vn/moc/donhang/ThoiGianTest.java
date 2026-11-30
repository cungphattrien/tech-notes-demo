package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Giờ đặt đơn, giờ vàng và doanh thu theo ngày trên một máy chủ chạy giờ UTC, quán ở Việt Nam (UTC+7).
class ThoiGianTest {

    ThucDon thucDon = ThucDon.cuaQuanMoc();

    @TempDir
    Path thuMuc;

    static Clock luc(String instant) {
        return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
    }

    Order donDaTra(String khach, String datLuc) {
        Order d = new Order(khach);
        d.themMon(thucDon.goi("ca-phe-sua"), 1);   // 35.000
        d.ghiGioDat(Instant.parse(datLuc));
        d.chuyenSang(OrderStatus.PAID);
        return d;
    }

    @Test
    void soDonGhiGioDatTuDongHo() {
        SoDonTrongNgay so = new SoDonTrongNgay(luc("2026-12-14T07:05:00Z"));
        Order don = new Order("Lan");

        so.nhan(don);

        assertEquals(Instant.parse("2026-12-14T07:05:00Z"), don.getDatLuc());
    }

    @Test
    void gioVangTinhTheoGioCuaQuanDuMayChuChayUtc() {
        Clock mayChu = luc("2026-12-14T07:05:00Z");                 // 14:05 ở Việt Nam
        Order don = new Order("Hùng");
        don.themMon(thucDon.goi("tra-dao"), 2);                       // 90.000

        GiamGioVang theoQuan = new GiamGioVang(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, mayChu, GiamGioVang.GIO_QUAN);
        GiamGioVang theoMay = new GiamGioVang(LocalTime.of(14, 0), LocalTime.of(16, 0), 20, mayChu);

        assertEquals(18_000, theoQuan.giam(don));
        assertEquals(0, theoMay.giam(don));                            // lỗi của constructor cũ trên máy chủ UTC
    }

    @Test
    void doanhThuTheoNgayVietNamKhongTheoNgayUtc() {
        SoDonTrongNgay so = new SoDonTrongNgay();
        so.nhan(donDaTra("Lan", "2026-12-13T16:30:00Z"));            // 23:30 ngày 13 ở Việt Nam
        so.nhan(donDaTra("Hùng", "2026-12-13T17:30:00Z"));           // 00:30 ngày 14 ở Việt Nam

        Map<LocalDate, Long> theoNgay = so.doanhThuTheoNgay(GiamGioVang.GIO_QUAN);

        assertEquals(Map.of(LocalDate.of(2026, 12, 13), 35_000L, LocalDate.of(2026, 12, 14), 35_000L), theoNgay);
    }

    @Test
    void donChoQuaMuoiLamPhut() {
        SoDonTrongNgay so = new SoDonTrongNgay(luc("2026-12-14T07:20:00Z"));
        Order lan = new Order("Lan");
        lan.ghiGioDat(Instant.parse("2026-12-14T07:01:00Z"));
        Order hung = new Order("Hùng");
        hung.ghiGioDat(Instant.parse("2026-12-14T07:12:00Z"));
        so.nhan(lan);
        so.nhan(hung);

        assertEquals(List.of(lan), so.donChoQua(Duration.ofMinutes(15)));
    }

    @Test
    void luuVaDocLaiGiuGioDat() throws IOException {
        Order lan = donDaTra("Lan", "2026-12-14T07:05:00Z");
        Path file = thuMuc.resolve("so-don.json");
        LuuDon luu = new LuuDon();

        luu.ghi(List.of(lan), file);

        assertEquals(true, Files.readString(file).contains("\"datLuc\" : \"2026-12-14T07:05:00Z\""));
        assertEquals(Instant.parse("2026-12-14T07:05:00Z"), luu.doc(file).get(0).getDatLuc());
    }

    @Test
    void fileCuKhongCoGioDatThiDatLucLaNull() throws IOException {
        Files.writeString(thuMuc.resolve("cu.json"), "[{\"khach\":\"Lan\",\"trangThai\":\"NEW\",\"dong\":[]}]");

        assertNull(new LuuDon().doc(thuMuc.resolve("cu.json")).get(0).getDatLuc());
    }
}
