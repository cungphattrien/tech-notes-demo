package vn.moc.donhang.thunghiem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import vn.moc.donhang.Order;
import vn.moc.donhang.ThucDon;

// Cách đầu tiên: đọc mọi dòng, map từng dòng thành Order, gom thành List. Không bắt lỗi nào.
public class ThuNhapBangStream {

    public static void main(String[] args) throws IOException {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        List<String> dong = Files.readAllLines(Path.of("du-lieu/ca-sang.txt"));

        List<Order> don = dong.stream()
                .filter(d -> !d.isBlank() && !d.startsWith("#"))
                .map(d -> docThang(d, thucDon))
                .toList();

        System.out.println("Nhập được " + don.size() + " đơn");
    }

    // Đọc thẳng một dòng, tin rằng dòng nào cũng đúng.
    static Order docThang(String dong, ThucDon thucDon) {
        String[] phan = dong.split(";");
        Order don = new Order(phan[0]);
        for (String mon : phan[1].split(",")) {
            String[] maVaSo = mon.split(":");
            don.themMon(thucDon.goi(maVaSo[0]), Integer.parseInt(maVaSo[1]));
        }
        return don;
    }
}
