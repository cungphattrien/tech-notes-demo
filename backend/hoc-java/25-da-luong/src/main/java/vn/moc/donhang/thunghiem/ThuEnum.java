package vn.moc.donhang.thunghiem;

import java.util.Arrays;
import vn.moc.donhang.Order;
import vn.moc.donhang.OrderStatus;
import vn.moc.donhang.SoDonTrongNgay;

// Enum OrderStatus: giá trị cố định, valueOf, ordinal, luật chuyển trạng thái và EnumMap.
public class ThuEnum {

    public static void main(String[] args) {
        System.out.println("values(): " + Arrays.toString(OrderStatus.values()));
        for (OrderStatus s : OrderStatus.values()) {
            System.out.printf("  %-9s ordinal=%d, moTa=%s, tiếp theo=%s%n", s, s.ordinal(), s.moTa(), s.tiepTheo());
        }

        System.out.println("valueOf(\"DONE\"): " + OrderStatus.valueOf("DONE"));
        for (String sai : new String[] {"done", "DONE "}) {
            try {
                OrderStatus.valueOf(sai);
            } catch (IllegalArgumentException e) {
                System.out.println("valueOf(\"" + sai + "\"): " + e.getMessage());
            }
        }

        SoDonTrongNgay so = new SoDonTrongNgay();
        Order lan = new Order("Lan");
        Order mai = new Order("Mai");
        Order hung = new Order("Hùng");
        so.nhan(lan);
        so.nhan(mai);
        so.nhan(hung);
        lan.chuyenSang(OrderStatus.PAID);
        lan.chuyenSang(OrderStatus.DONE);
        mai.chuyenSang(OrderStatus.CANCELLED);
        try {
            lan.chuyenSang(OrderStatus.CANCELLED);
        } catch (IllegalStateException e) {
            System.out.println("Hủy đơn của Lan: " + e.getMessage());
        }
        System.out.println("Đếm theo trạng thái: " + so.demTheoTrangThai());
    }
}
