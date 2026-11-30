import vn.moc.donhang.OrderStatus;

// Biên dịch tay để xem lỗi: javac -cp ../target/classes -d ../target/loi ThieuTrangThai.java
public class ThieuTrangThai {

    static String mauNhan(OrderStatus s) {
        return switch (s) {
            case NEW -> "xám";
            case PAID -> "xanh dương";
            case DONE -> "xanh lá";
        };
    }
}
