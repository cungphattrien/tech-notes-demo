import java.util.List;
import vn.moc.donhang.Order;

// Biên dịch tay để xem lỗi: javac -cp ../target/classes -d ../target/loi BienTrongLambda.java
public class BienTrongLambda {

    public static void main(String[] args) {
        List<Order> dons = List.of(new Order("Lan"), new Order("Mai"));
        long tong = 0;
        dons.forEach(don -> tong += don.phaiTra());
        System.out.println(tong);
    }
}
