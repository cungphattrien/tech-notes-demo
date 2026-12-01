package vn.moc.donhang.thunghiem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import vn.moc.donhang.LuuDon;
import vn.moc.donhang.Order;
import vn.moc.donhang.SoDonTrongNgay;
import vn.moc.donhang.ThucDon;

// Đơn vào sổ lúc 14:05 giờ Việt Nam (máy chủ chạy giờ UTC). Lưu ra JSON, đọc lại, hiển thị theo giờ của quán.
public class ThuLuuGioDat {

    public static void main(String[] args) throws IOException {
        Clock mayChu = Clock.fixed(Instant.parse("2026-12-14T07:05:00Z"), ZoneOffset.UTC);
        SoDonTrongNgay so = new SoDonTrongNgay(mayChu);
        Order hung = new Order("Hùng");
        hung.themMon(ThucDon.cuaQuanMoc().goi("tra-dao"), 2);
        so.nhan(hung);

        Path file = Path.of("du-lieu", "so-don", "gio-dat.json");
        LuuDon luu = new LuuDon();
        luu.ghi(List.of(hung), file);
        String json = Files.readString(file);
        System.out.println("trong file:  " + json.lines().filter(l -> l.contains("datLuc")).findFirst().orElseThrow().strip());

        Order docLai = luu.doc(file).get(0);
        DateTimeFormatter hienThi = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
        System.out.println("đọc lại:     " + docLai.getDatLuc());
        System.out.println("in cho quán: " + docLai.getDatLuc().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).format(hienThi));
    }
}
