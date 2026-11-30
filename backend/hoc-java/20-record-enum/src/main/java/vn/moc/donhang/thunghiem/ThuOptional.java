package vn.moc.donhang.thunghiem;

import java.util.Optional;
import vn.moc.donhang.Order;
import vn.moc.donhang.SoDonTrongNgay;
import vn.moc.donhang.ThucDon;

// Cách dùng Optional từ sổ đơn, và ba cái bẫy hay gặp.
public class ThuOptional {

    static int soLanTaoDonMoi = 0;

    static Order donKhachVangLai() {
        soLanTaoDonMoi++;
        return new Order("Khách vãng lai");
    }

    public static void main(String[] args) {
        SoDonTrongNgay so = new SoDonTrongNgay();
        Order lan = new Order("Lan");
        lan.themMon(ThucDon.cuaQuanMoc().goi("tra-dao"), 2);
        so.nhan(lan);

        // 1. Lấy giá trị kèm giá trị thay thế, không cần if/null.
        System.out.println("Mã 1 của: " + so.tim(1).map(Order::getCustomerName).orElse("(không có)"));
        System.out.println("Mã 7 của: " + so.tim(7).map(Order::getCustomerName).orElse("(không có)"));

        // 2. Không có thì báo lỗi có nghĩa, thay vì NullPointerException ở một dòng khác.
        try {
            so.tim(7).orElseThrow(() -> new IllegalArgumentException("Không có đơn mã 7"));
        } catch (IllegalArgumentException e) {
            System.out.println("orElseThrow: " + e.getMessage());
        }

        // Bẫy 1: get() khi rỗng.
        try {
            so.tim(7).get();
        } catch (RuntimeException e) {
            System.out.println("Bẫy get(): " + e);
        }

        // Bẫy 2: Optional.of(null).
        try {
            Optional.of(so.soDon() > 5 ? lan : null);
        } catch (RuntimeException e) {
            System.out.println("Bẫy Optional.of(null): " + e.getClass().getSimpleName());
        }

        // Bẫy 3: orElse luôn tính giá trị thay thế, kể cả khi đã có đơn; orElseGet chỉ tính khi rỗng.
        so.tim(1).orElse(donKhachVangLai());
        System.out.println("orElse khi đã có đơn mã 1: tạo đơn mới " + soLanTaoDonMoi + " lần");
        soLanTaoDonMoi = 0;
        so.tim(1).orElseGet(ThuOptional::donKhachVangLai);
        System.out.println("orElseGet khi đã có đơn mã 1: tạo đơn mới " + soLanTaoDonMoi + " lần");
    }
}
