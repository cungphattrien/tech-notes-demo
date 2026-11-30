package vn.moc.donhang.thunghiem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import vn.moc.donhang.Order;
import vn.moc.donhang.ThucDon;

// Cùng một việc "sắp đơn theo tiền phải trả, đơn đắt lên đầu", viết ba cách: anonymous class, lambda, method reference.
public class ThuLambda {

    static List<Order> taoDon() {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        Order lan = new Order("Lan");
        lan.themMon(thucDon.goi("tra-dao"), 2);              // 90.000
        Order mai = new Order("Mai");
        mai.themMon(thucDon.goi("ca-phe-sua"), 1);           // 35.000
        Order hung = new Order("Hùng");
        hung.themMon(thucDon.goi("tra-dao"), 3);             // 135.000, từ 100.000 giảm 10%: phải trả 121.500
        return new ArrayList<>(List.of(lan, mai, hung));
    }

    static List<String> ten(List<Order> dons) {
        List<String> ds = new ArrayList<>();
        for (Order d : dons) {
            ds.add(d.getCustomerName() + " " + d.phaiTra());
        }
        return ds;
    }

    public static void main(String[] args) {
        // 1. Anonymous class: cách viết trước Java 8.
        List<Order> a = taoDon();
        a.sort(new Comparator<Order>() {
            @Override
            public int compare(Order x, Order y) {
                return Long.compare(y.phaiTra(), x.phaiTra());
            }
        });
        System.out.println("Anonymous class:  " + ten(a));

        // 2. Lambda: chỉ còn tham số và phần thân. Comparator có đúng một method trừu tượng (functional interface).
        List<Order> b = taoDon();
        b.sort((x, y) -> Long.compare(y.phaiTra(), x.phaiTra()));
        System.out.println("Lambda:           " + ten(b));

        // 3. Method reference: Order::phaiTra nghĩa là "với mỗi đơn, gọi phaiTra()".
        List<Order> c = taoDon();
        c.sort(Comparator.comparingLong(Order::phaiTra).reversed());
        System.out.println("Method reference: " + ten(c));

        // Lambda cũng là một giá trị: gán vào biến, truyền đi, ghép lại.
        Predicate<Order> donLon = don -> don.phaiTra() >= 100_000;
        Predicate<Order> cuaLan = don -> don.getCustomerName().equals("Lan");
        for (Order d : taoDon()) {
            System.out.printf("%-4s đơn lớn: %-5b của Lan hoặc đơn lớn: %b%n",
                    d.getCustomerName(), donLon.test(d), cuaLan.or(donLon).test(d));
        }
    }
}
