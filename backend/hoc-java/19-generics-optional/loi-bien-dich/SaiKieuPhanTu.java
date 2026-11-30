import java.util.ArrayList;
import java.util.List;
import vn.moc.donhang.Order;

// Biên dịch tay để xem lỗi: javac -cp ../target/classes -d /tmp SaiKieuPhanTu.java
public class SaiKieuPhanTu {
    public static void main(String[] args) {
        List<Order> dons = new ArrayList<>();
        dons.add(new Order("Lan"));
        dons.add("Mai");
    }
}
