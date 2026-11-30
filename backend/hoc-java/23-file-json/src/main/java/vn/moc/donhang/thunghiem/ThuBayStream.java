package vn.moc.donhang.thunghiem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import vn.moc.donhang.Order;

// Bốn cái bẫy hay gặp với Stream.
public class ThuBayStream {

    public static void main(String[] args) {
        List<Order> dons = List.of(new Order("Lan"), new Order("Mai"), new Order("Lan"));

        // 1. Một stream chỉ dùng được một lần.
        Stream<Order> s = dons.stream();
        System.out.println("Lần 1: " + s.count() + " đơn");
        try {
            s.count();
        } catch (IllegalStateException e) {
            System.out.println("Lần 2: " + e.getMessage());
        }

        // 2. toMap mà hai phần tử cùng khóa: Lan có hai đơn.
        try {
            Map<String, Order> theoKhach = dons.stream()
                    .collect(Collectors.toMap(Order::getCustomerName, don -> don));
            System.out.println(theoKhach);
        } catch (IllegalStateException e) {
            System.out.println("toMap: " + e.getMessage().replaceAll("@[0-9a-f]+", "@..."));
        }

        // 3. toList() trả danh sách không sửa được (Java 16+); Collectors.toList() thì sửa được.
        List<String> ten = dons.stream().map(Order::getCustomerName).toList();
        try {
            ten.add("Hùng");
        } catch (UnsupportedOperationException e) {
            System.out.println("toList().add: UnsupportedOperationException");
        }
        List<String> tenSuaDuoc = dons.stream().map(Order::getCustomerName).collect(Collectors.toList());
        tenSuaDuoc.add("Hùng");
        System.out.println("Collectors.toList().add: " + tenSuaDuoc);

        // 4. Stream song song + forEach ghi vào ArrayList dùng chung: nhiều luồng cùng ghi, mất phần tử.
        for (int lan = 1; lan <= 3; lan++) {
            List<Long> ketQua = new ArrayList<>();
            try {
                LongStream.rangeClosed(1, 100_000).parallel().forEach(ketQua::add);
                System.out.println("parallel forEach lần " + lan + ": " + ketQua.size() + " phần tử (đúng phải là 100000)");
            } catch (RuntimeException e) {
                System.out.println("parallel forEach lần " + lan + ": " + e.getClass().getSimpleName());
            }
        }
        List<Long> dung = LongStream.rangeClosed(1, 100_000).parallel().boxed().toList();
        System.out.println("parallel toList: " + dung.size() + " phần tử");
    }
}
