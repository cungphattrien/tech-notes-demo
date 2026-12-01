package vn.moc.donhang.thunghiem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import vn.moc.donhang.Order;
import vn.moc.donhang.ThucDon;

// Cách thứ hai: bắt mọi Exception rồi bỏ qua ("nuốt lỗi"). Chương trình không dừng nữa, nhưng...
public class ThuNuotLoi {

    public static void main(String[] args) throws IOException {
        List<String> dong = Files.readAllLines(Path.of("du-lieu/ca-sang.txt"));

        System.out.println("Lần 1, thực đơn bình thường: nhập được " + nhap(dong, ThucDon.cuaQuanMoc()) + " đơn");
        // Một lỗi lập trình: quên tạo thực đơn. Mọi dòng đều ném NullPointerException, và cũng bị nuốt luôn.
        System.out.println("Lần 2, quên tạo thực đơn: nhập được " + nhap(dong, null) + " đơn");
    }

    static int nhap(List<String> dong, ThucDon thucDon) {
        List<Order> don = new ArrayList<>();
        for (String d : dong) {
            if (d.isBlank() || d.startsWith("#")) {
                continue;
            }
            try {
                don.add(ThuNhapBangStream.docThang(d, thucDon));
            } catch (Exception e) {
                // bỏ qua dòng lỗi
            }
        }
        return don.size();
    }
}
