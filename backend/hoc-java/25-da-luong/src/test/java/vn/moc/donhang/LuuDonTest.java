package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.core.JacksonException;

// Lưu sổ đơn ra JSON và đọc lại. @TempDir: JUnit tạo một thư mục tạm riêng cho mỗi test rồi tự xóa.
class LuuDonTest {

    ThucDon thucDon = ThucDon.cuaQuanMoc();
    LuuDon luu = new LuuDon();

    @TempDir
    Path thuMuc;

    @Test
    void ghiRoiDocLaiGiuNguyenDon() throws IOException {
        Order hung = Order.choKhach("Hùng")
                .diaChiGiao("12 Lý Thường Kiệt, Quận 10")
                .soDienThoai("090 123 4567")
                .ghiChu("Ít đá; gọi trước khi tới")
                .tao();
        hung.themMon(thucDon.goi("tra-dao", TuyChon.DA), 2);
        hung.themMon(thucDon.goi("banh-mi-que"), 1);
        hung.chuyenSang(OrderStatus.PAID);
        Path file = thuMuc.resolve("so-don.json");

        luu.ghi(List.of(hung), file);
        Order docLai = luu.doc(file).get(0);

        assertEquals("Hùng", docLai.getCustomerName());
        assertEquals(OrderStatus.PAID, docLai.getStatus());
        assertEquals("Ít đá; gọi trước khi tới", docLai.getGhiChu());
        assertEquals("0901234567", docLai.getSoDienThoai());
        assertEquals(hung.phaiTra(), docLai.phaiTra());          // 99.900: cùng dòng món, cùng giảm giá
        assertEquals("Trà đào (đá)", docLai.getLines().get(0).getItemName());
    }

    @Test
    void donDocLaiGiuGiaLucDatKhongHoiLaiThucDon() throws IOException {
        // Lúc đặt, trà đào còn 40.000 (thực đơn bây giờ là 45.000).
        Files.writeString(thuMuc.resolve("cu.json"), """
                [{"khach":"Lan","trangThai":"DONE",
                  "dong":[{"ma":"MON-3","ten":"Trà đào","soLuong":2,"donGia":40000,"duocGiamGia":true}]}]""");

        Order lan = luu.doc(thuMuc.resolve("cu.json")).get(0);

        assertEquals(80_000, lan.tongTien());
        assertEquals(OrderStatus.DONE, lan.getStatus());
    }

    @Test
    void ghiVaoThuMucChuaCoVaKhongDeLaiFileTam() throws IOException {
        Path file = thuMuc.resolve("2026").resolve("12").resolve("so-don.json");
        Order lan = new Order("Lan");
        lan.themMon(thucDon.goi("bac-xiu"), 1);

        luu.ghi(List.of(lan), file);
        luu.ghi(List.of(lan, lan), file);                        // ghi lần hai đè lên lần một

        assertEquals(2, luu.doc(file).size());
        try (Stream<Path> tep = Files.list(file.getParent())) {
            assertEquals(List.of(file.getFileName()), tep.map(Path::getFileName).toList());
        }
    }

    @Test
    void trangThaiGoSaiNemJacksonExceptionLaUnchecked() throws IOException {
        Files.writeString(thuMuc.resolve("sai.json"), "[{\"khach\":\"Lan\",\"trangThai\":\"PAI\",\"dong\":[]}]");

        JacksonException e = assertThrows(JacksonException.class, () -> luu.doc(thuMuc.resolve("sai.json")));

        assertTrue(e.getOriginalMessage().contains("not one of the values accepted"));
        assertTrue(e instanceof RuntimeException);                // Jackson 3: không cần khai báo throws
    }

    @Test
    void truongLaVaThieuDanhSachMonKhongLamHongFile() throws IOException {
        Files.writeString(thuMuc.resolve("la.json"), "[{\"khach\":\"Lan\",\"trangThai\":\"NEW\",\"bep\":\"ít ngọt\"}]");

        Order lan = luu.doc(thuMuc.resolve("la.json")).get(0);

        assertEquals("Lan", lan.getCustomerName());
        assertTrue(lan.getLines().isEmpty());
    }
}
