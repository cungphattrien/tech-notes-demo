package vn.moc.donhang.thunghiem;

import vn.moc.donhang.Order;
import vn.moc.donhang.OrderStatus;
import vn.moc.donhang.SoDonTrongNgay;
import vn.moc.donhang.ThucDon;
import vn.moc.donhang.TuyChon;

// Báo cáo cuối ngày của quán Mộc: doanh thu, thống kê đơn đã thu tiền, khách chi nhiều nhất.
public class ThuDoanhThu {

    public static void main(String[] args) {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        SoDonTrongNgay so = new SoDonTrongNgay();

        Order lan = new Order("Lan");                       // 2 trà đào: 90.000, đã xong
        lan.themMon(thucDon.goi("tra-dao"), 2);
        Order mai = new Order("Mai");                       // 1 cà phê sữa: 35.000, đã hủy
        mai.themMon(thucDon.goi("ca-phe-sua"), 1);
        Order hung = new Order("Hùng");                     // 3 trà đào đá: 144.000, giảm 10%, đã trả
        hung.themMon(thucDon.goi("tra-dao", TuyChon.DA), 3);
        Order lan2 = new Order("lan ");                     // 2 bánh mì que: 30.000, đã trả
        lan2.themMon(thucDon.goi("banh-mi-que"), 2);
        Order bao = new Order("Bảo");                       // 1 bạc xỉu: 39.000, chưa trả
        bao.themMon(thucDon.goi("bac-xiu"), 1);
        for (Order d : new Order[] {lan, mai, hung, lan2, bao}) {
            so.nhan(d);
        }
        lan.chuyenSang(OrderStatus.PAID);
        lan.chuyenSang(OrderStatus.DONE);
        mai.chuyenSang(OrderStatus.CANCELLED);
        hung.chuyenSang(OrderStatus.PAID);
        lan2.chuyenSang(OrderStatus.PAID);

        System.out.println("Đếm theo trạng thái: " + so.demTheoTrangThai());
        System.out.println("Doanh thu: " + so.doanhThu());
        System.out.println("Thống kê đơn đã thu: " + so.thongKeDonDaThu());
        System.out.println("Khách chi nhiều nhất: " + so.khachChiNhieuNhat().orElseThrow());
        System.out.println("Đơn của Lan: " + so.donCua("LAN").size() + ", khách trong ngày: " + so.khachTrongNgay());
    }
}
