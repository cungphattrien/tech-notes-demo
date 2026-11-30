package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SoDonTrongNgayTest {

    ThucDon thucDon;
    SoDonTrongNgay so;

    @BeforeEach
    void chuanBi() {
        thucDon = ThucDon.cuaQuanMoc();
        so = new SoDonTrongNgay();
    }

    Order don(String khach, String ma, int soLuong) {
        Order d = new Order(khach);
        d.themMon(thucDon.goi(ma), soLuong);
        return d;
    }

    @Test
    void huyMotDonKhongLamLechMaCacDonKhac() {
        so.nhan(don("Lan", "tra-dao", 1));
        so.nhan(don("Mai", "tra-dao", 1));
        Order hung = don("Hùng", "tra-dao", 1);
        so.nhan(hung);

        assertEquals(true, so.huy(2));
        assertSame(hung, so.tim(3).orElseThrow());   // bản List cũ trả về sai đơn ở đây
        assertTrue(so.tim(2).isEmpty());
        assertFalse(so.huy(2));               // hủy lần hai: không còn gì để hủy
    }

    @Test
    void maKhongDungLaiSauKhiHuy() {
        so.nhan(don("Lan", "tra-dao", 1));
        so.huy(1);

        assertEquals(2, so.nhan(don("Mai", "tra-dao", 1)));
    }

    @Test
    void phaTheoThuTuNhanVaBoQuaDonDaHuy() {
        so.nhan(don("Lan", "tra-dao", 1));
        so.nhan(don("Mai", "tra-dao", 1));
        so.nhan(don("Hùng", "tra-dao", 1));
        so.huy(2);

        assertEquals(Optional.of(1L), so.phaTiep());
        assertEquals(Optional.of(3L), so.phaTiep());
        assertEquals(Optional.empty(), so.phaTiep());
    }

    @Test
    void khachTrongNgayMoiNguoiMotLanTheoThuTuToi() {
        so.nhan(don("Mai", "tra-dao", 1));
        so.nhan(don("Lan", "tra-dao", 1));
        so.nhan(don("mai ", "ca-phe-sua", 1));
        so.nhan(don("Hùng", "tra-dao", 1));

        assertEquals(List.of("Mai", "Lan", "Hùng"), List.copyOf(so.khachTrongNgay()));
        assertEquals(2, so.donCua("MAI").size());
    }

    @Test
    void boDonRongKeCaKhiHaiDonRongNamCuoi() {
        so.nhan(don("Lan", "tra-dao", 1));
        so.nhan(don("Mai", "tra-dao", 1));
        so.nhan(new Order("Hùng"));           // hai đơn rỗng ở cuối: ca mà for-each bỏ sót đơn cuối
        so.nhan(new Order("Bảo"));

        assertEquals(2, so.boDonRong());
        assertEquals(2, so.soDon());
        assertEquals(2, so.soDonChoPha());
    }

    @Test
    void demSoLuongVaBanChayNhat() {
        so.nhan(don("Lan", "tra-dao", 2));
        so.nhan(don("Mai", "ca-phe-sua", 1));
        so.nhan(don("Hùng", "tra-dao", 1));
        so.nhan(don("Bảo", "banh-mi-que", 2));

        assertEquals(Map.of("Trà đào", 3, "Cà phê sữa", 1, "Bánh mì que", 2), so.soLuongTheoMon());
        List<MonBanChay> top = so.banChayNhat(2);
        assertEquals(new MonBanChay("Trà đào", 3), top.get(0));
        assertEquals(new MonBanChay("Bánh mì que", 2), top.get(1));
        assertEquals(3, so.banChayNhat(10).size());
    }

    @Test
    void comboKhongKeThuTuGoiMon() {
        Order lan = don("Lan", "tra-dao", 1);
        lan.themMon(thucDon.goi("banh-mi-que"), 1);
        Order hung = don("Hùng", "banh-mi-que", 2);   // gọi bánh trước, trà đào sau
        hung.themMon(thucDon.goi("tra-dao"), 1);
        so.nhan(lan);
        so.nhan(hung);
        so.nhan(don("Mai", "tra-dao", 1));
        so.nhan(new Order("Bảo"));                     // đơn rỗng không phải combo nào

        Map<Set<String>, Integer> combo = so.demTheoCombo();

        assertEquals(2, combo.size());
        assertEquals(2, combo.get(Set.of("Trà đào", "Bánh mì que")));
        assertEquals(1, combo.get(Set.of("Trà đào")));
    }

    @Test
    void khoaCuaComboKhongSuaDuoc() {
        so.nhan(don("Lan", "tra-dao", 1));
        Set<String> khoa = so.demTheoCombo().keySet().iterator().next();

        // Khóa bất biến: không ai đổi được nó sau khi đã nằm trong map, nên không bao giờ bị "lạc".
        assertThrows(UnsupportedOperationException.class, () -> khoa.add("Cà phê sữa"));
    }
}
