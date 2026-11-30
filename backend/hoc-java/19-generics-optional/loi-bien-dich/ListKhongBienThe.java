import java.util.List;
import vn.moc.donhang.CoTheBan;
import vn.moc.donhang.DoUong;
import vn.moc.donhang.Voucher;

// Biên dịch tay để xem lỗi: javac -cp ../target/classes -d /tmp ListKhongBienThe.java
public class ListKhongBienThe {

    static long tongTien(List<CoTheBan> hang) {
        long tong = 0;
        for (CoTheBan h : hang) {
            tong += h.donGia();
        }
        return tong;
    }

    public static void main(String[] args) {
        List<DoUong> doUong = List.of(new DoUong(1, "Cà phê sữa", 35_000));
        System.out.println(tongTien(doUong));

        List<? extends CoTheBan> chiDoc = doUong;
        chiDoc.add(new Voucher(100_000));
    }
}
