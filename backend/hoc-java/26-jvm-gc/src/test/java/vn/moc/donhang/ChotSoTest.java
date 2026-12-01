package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

// Chốt sổ cuối ngày: lấy hết đơn ra, sổ trống lại, mã đơn của ngày mới không trùng mã cũ.
class ChotSoTest {

    @Test
    void chotNgayTraVeMoiDonVaLamTrongSo() {
        SoDonTrongNgay so = new SoDonTrongNgay();
        Order lan = new Order("Lan");
        Order hung = new Order("Hùng");
        so.nhan(lan);
        so.nhan(hung);

        List<Order> caNgay = so.chotNgay();

        assertEquals(List.of(lan, hung), caNgay);
        assertEquals(0, so.soDon());
        assertEquals(0, so.soDonChoPha());
        assertTrue(so.phaTiep().isEmpty());
    }

    @Test
    void maDonNgayMoiTiepTucTangKhongQuayVeMot() {
        SoDonTrongNgay so = new SoDonTrongNgay();
        so.nhan(new Order("Lan"));
        so.nhan(new Order("Hùng"));
        so.chotNgay();

        long maMoi = so.nhan(new Order("Mai"));

        assertEquals(3, maMoi);
    }
}
