package vn.moc.donhang.thunghiem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import vn.moc.donhang.LuuDon;
import vn.moc.donhang.Order;
import vn.moc.donhang.OrderStatus;
import vn.moc.donhang.ThucDon;
import vn.moc.donhang.TuyChon;

// Lưu ba đơn ra JSON, in file, đọc lại và so số tiền.
public class ThuLuuDon {

    public static void main(String[] args) throws IOException {
        ThucDon thucDon = ThucDon.cuaQuanMoc();

        Order lan = new Order("Lan");
        lan.themMon(thucDon.goi("tra-dao", TuyChon.DA), 2);
        lan.themMon(thucDon.goi("banh-mi-que"), 1);
        lan.chuyenSang(OrderStatus.PAID);

        Order hung = Order.choKhach("Hùng")
                .diaChiGiao("12 Lý Thường Kiệt, Quận 10")
                .soDienThoai("090 123 4567")
                .ghiChu("Ít đá; gọi trước khi tới")      // có dấu ; mà định dạng tự chế của bài trước không chứa nổi
                .tao();
        hung.themMon(thucDon.goi("ca-phe-sua"), 1);

        Order mai = new Order("Mai");
        mai.themMon(thucDon.goi("bac-xiu"), 1);
        mai.chuyenSang(OrderStatus.CANCELLED);

        Path file = Path.of("du-lieu", "so-don", "2026-12-12.json");
        LuuDon luu = new LuuDon();
        luu.ghi(List.of(lan, hung, mai), file);
        System.out.println(Files.readString(file));

        List<Order> docLai = luu.doc(file);
        for (Order d : docLai) {
            System.out.printf("%-5s %-10s %,7d đồng  giao: %s%n", d.getCustomerName(), d.getStatus(), d.phaiTra(),
                    d.laDonGiao() ? d.getDiaChiGiao() + " (" + d.getGhiChu() + ")" : "không");
        }
    }
}
