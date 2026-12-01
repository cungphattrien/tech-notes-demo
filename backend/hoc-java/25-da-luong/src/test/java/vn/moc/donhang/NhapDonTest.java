package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

// Nhập file đơn cuối ca: dòng sai không làm mất dòng đúng, lỗi có số dòng, file thiếu báo IOException.
class NhapDonTest {

    NhapDon nhapDon = new NhapDon(ThucDon.cuaQuanMoc());

    KetQuaNhap nhap(String... dong) throws IOException {
        return nhapDon.nhap(new BufferedReader(new StringReader(String.join("\n", dong))));
    }

    @Test
    void dongDungThanhDonVoiDungTrangThai() throws IOException {
        KetQuaNhap kq = nhap("Lan;tra-dao:2,banh-mi-que:1;PAID", "Hùng;ca-phe-sua:1;DONE");

        assertEquals(2, kq.donHopLe().size());
        assertEquals(OrderStatus.PAID, kq.donHopLe().get(0).getStatus());
        assertEquals(94_500, kq.donHopLe().get(0).phaiTra());   // 105.000 - 10%
        assertEquals(OrderStatus.DONE, kq.donHopLe().get(1).getStatus());
        assertTrue(kq.dongLoi().isEmpty());
    }

    @Test
    void motDongSaiKhongLamMatCacDongDung() throws IOException {
        KetQuaNhap kq = nhap("Lan;tra-dao:2;PAID", "Mai;bac-xiu:hai;PAID", "Bảo;bac-xiu:1;NEW");

        assertEquals(2, kq.donHopLe().size());
        assertEquals(1, kq.dongLoi().size());
        DongLoi loi = kq.dongLoi().get(0);
        assertEquals(2, loi.soDong());
        assertEquals("Mai;bac-xiu:hai;PAID", loi.noiDung());
    }

    @Test
    void soDongTinhCaDongChuThichVaDongTrong() throws IOException {
        KetQuaNhap kq = nhap("# đầu file", "", "Nam;tra-sua:1;NEW");

        assertEquals(3, kq.dongLoi().get(0).soDong());
    }

    @Test
    void loiCoCauseLaExceptionGoc() {
        DongDonLoiException e = assertThrows(DongDonLoiException.class,
                () -> nhapDon.docDong("Mai;bac-xiu:hai;PAID", 4));

        assertEquals("Dòng 4: For input string: \"hai\"", e.getMessage());
        assertInstanceOf(NumberFormatException.class, e.getCause());
    }

    @Test
    void moiLoaiDuLieuSaiDeuThanhDongLoi() throws IOException {
        KetQuaNhap kq = nhap(
                "Nam;tra-sua:1;NEW",          // mã món lạ
                "Phúc;ca-phe-den:0;PAID",     // số lượng 0
                "Thảo;ca-phe-sua:2;PAI",      // trạng thái gõ sai
                " ;bac-xiu:1;NEW",            // tên trống
                "Vy;banh-mi-que:3");          // thiếu trạng thái

        assertEquals(0, kq.donHopLe().size());
        assertEquals(5, kq.dongLoi().size());
    }

    @Test
    void boKyTuBomODauFileTuExcel() throws IOException {
        KetQuaNhap kq = nhap("\uFEFFLan;tra-dao:2;PAID");

        assertEquals("Lan", kq.donHopLe().get(0).getCustomerName());
    }

    @Test
    void fileKhongCoNemNoSuchFileException() {
        assertThrows(NoSuchFileException.class, () -> nhapDon.nhapFile(Path.of("du-lieu/khong-co.txt")));
    }
}
