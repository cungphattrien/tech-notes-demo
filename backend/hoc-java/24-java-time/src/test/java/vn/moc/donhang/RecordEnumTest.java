package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RecordEnumTest {

    @ParameterizedTest
    @CsvSource({
        "NEW, PAID, true", "NEW, CANCELLED, true", "NEW, DONE, false",
        "PAID, DONE, true", "PAID, CANCELLED, true", "PAID, NEW, false",
        "DONE, CANCELLED, false", "CANCELLED, NEW, false"})
    void luatChuyenTrangThai(OrderStatus tu, OrderStatus sang, boolean duoc) {
        assertEquals(duoc, tu.coTheChuyenSang(sang));
    }

    @Test
    void donDaXongKhongHuyDuocVaGiuNguyenTrangThai() {
        Order don = new Order("Lan");
        don.chuyenSang(OrderStatus.PAID);
        don.chuyenSang(OrderStatus.DONE);

        IllegalStateException loi = assertThrows(IllegalStateException.class, () -> don.chuyenSang(OrderStatus.CANCELLED));
        assertEquals("Không chuyển được đơn từ DONE sang CANCELLED", loi.getMessage());
        assertEquals(OrderStatus.DONE, don.getStatus());
    }

    @Test
    void demTheoTrangThaiCoDuBonTrangThai() {
        SoDonTrongNgay so = new SoDonTrongNgay();
        Order lan = new Order("Lan");
        so.nhan(lan);
        so.nhan(new Order("Mai"));
        lan.chuyenSang(OrderStatus.PAID);

        Map<OrderStatus, Long> dem = so.demTheoTrangThai();
        assertEquals(List.of(OrderStatus.NEW, OrderStatus.PAID, OrderStatus.DONE, OrderStatus.CANCELLED), List.copyOf(dem.keySet()));
        assertEquals(List.of(1L, 1L, 0L, 0L), List.copyOf(dem.values()));
    }

    @Test
    void recordSoBangTheoGiaTriVaKiemTraKhiTao() {
        assertEquals(new MonBanChay("Trà đào", 3), new MonBanChay("Trà đào", 3));
        assertThrows(IllegalArgumentException.class, () -> new MonBanChay(" ", 3));
        assertThrows(IllegalArgumentException.class, () -> new MonBanChay("Trà đào", 0));
    }

    @Test
    void comboChepSetKhiTaoNenSuaSetGocKhongAnhHuong() {
        Set<String> mon = new HashSet<>(Set.of("Trà đào", "Bánh mì que"));
        ComboBanChay combo = new ComboBanChay(mon, 2);
        Set<ComboBanChay> daThongKe = new HashSet<>(Set.of(combo));

        mon.add("Cà phê sữa");

        assertEquals(Set.of("Trà đào", "Bánh mì que"), combo.mon());
        assertTrue(daThongKe.contains(combo));
        assertThrows(UnsupportedOperationException.class, () -> combo.mon().add("Bạc xỉu"));
        assertFalse(combo.mon().contains("Cà phê sữa"));
    }

    @Test
    void comboPhoBienTraRecord() {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        SoDonTrongNgay so = new SoDonTrongNgay();
        for (String khach : new String[] {"Lan", "Hùng"}) {
            Order d = new Order(khach);
            d.themMon(thucDon.goi("tra-dao"), 1);
            d.themMon(thucDon.goi("banh-mi-que"), 1);
            so.nhan(d);
        }

        assertEquals(List.of(new ComboBanChay(Set.of("Trà đào", "Bánh mì que"), 2)), so.comboPhoBien(1));
    }
}
