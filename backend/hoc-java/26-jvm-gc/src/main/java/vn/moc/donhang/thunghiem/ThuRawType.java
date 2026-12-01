package vn.moc.donhang.thunghiem;

import java.util.ArrayList;
import java.util.List;
import vn.moc.donhang.Order;

// Code kiểu cũ (trước Java 5, hoặc viết vội): List không có tham số kiểu, gọi là raw type.
// Trình biên dịch chỉ cảnh báo, không báo lỗi, và lỗi thật chỉ lộ ra lúc đọc danh sách.
public class ThuRawType {

    static List donTrongNgay() {
        List ds = new ArrayList();
        ds.add(new Order("Lan"));
        ds.add("Mai");                  // đưa nhầm tên khách thay vì đơn: không có lỗi biên dịch nào
        ds.add(new Order("Hùng"));
        return ds;
    }

    public static void main(String[] args) {
        List<Order> dons = donTrongNgay();          // chỉ có cảnh báo "unchecked conversion"
        System.out.println("Sổ có " + dons.size() + " đơn");
        for (Order don : dons) {                    // ClassCastException ở phần tử thứ hai
            System.out.println("Đơn của " + don.getCustomerName());
        }
    }
}
