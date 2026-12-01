package vn.moc.donhang.thunghiem;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// Stream "lười": các bước trung gian (filter, map) chỉ chạy khi có bước kết thúc (toList, findFirst...).
// Mỗi phần tử đi hết cả dây chuyền rồi mới tới phần tử sau, và findFirst dừng ngay khi thấy kết quả.
public class ThuStreamLuoi {

    public static void main(String[] args) {
        List<Long> tienCacDon = List.of(35_000L, 90_000L, 121_500L, 15_000L, 158_000L);

        System.out.println("1. Chỉ có filter và map, không có bước kết thúc:");
        Stream<Long> chuaChay = tienCacDon.stream()
                .filter(t -> {
                    System.out.println("   filter " + t);
                    return t >= 100_000;
                })
                .map(t -> t / 1_000);
        System.out.println("   (chưa có dòng filter nào được in)");

        System.out.println("2. Thêm findFirst:");
        Optional<Long> donLonDauTien = chuaChay.findFirst();
        System.out.println("   kết quả: " + donLonDauTien.orElseThrow() + " nghìn");

        System.out.println("3. toList: đi hết danh sách, mỗi phần tử qua filter rồi mới qua map:");
        List<Long> tatCa = tienCacDon.stream()
                .filter(t -> {
                    System.out.println("   filter " + t);
                    return t >= 100_000;
                })
                .map(t -> {
                    System.out.println("   map    " + t);
                    return t / 1_000;
                })
                .toList();
        System.out.println("   kết quả: " + tatCa);
    }
}
