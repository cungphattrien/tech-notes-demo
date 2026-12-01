package vn.moc.donhang.thunghiem;

import java.util.ArrayList;
import java.util.List;
import vn.moc.donhang.Banh;
import vn.moc.donhang.CoTheBan;
import vn.moc.donhang.DoUong;
import vn.moc.donhang.MenuItem;

// ? extends và ? super: viết một method nhận được List<DoUong>, List<Banh>... thay vì chỉ List<CoTheBan>.
public class ThuWildcard {

    // Đọc từ danh sách: mọi phần tử ít nhất là CoTheBan, nên gọi donGia() được. Không thêm được gì vào.
    static long tongTien(List<? extends CoTheBan> hang) {
        long tong = 0;
        for (CoTheBan h : hang) {
            tong += h.donGia();
        }
        return tong;
    }

    // Ghi vào danh sách: danh sách nào chứa được DoUong (List<DoUong>, List<MenuItem>, List<Object>...) đều nhận.
    static void themTraDao(List<? super DoUong> ds) {
        ds.add(new DoUong(3, "Trà đào", 45_000));
    }

    public static void main(String[] args) {
        List<DoUong> doUong = List.of(new DoUong(1, "Cà phê sữa", 35_000), new DoUong(2, "Bạc xỉu", 39_000));
        List<Banh> banh = List.of(new Banh(4, "Bánh mì que", 15_000));
        System.out.println("Tổng đồ uống: " + tongTien(doUong) + ", tổng bánh: " + tongTien(banh));

        List<MenuItem> monHomNay = new ArrayList<>(banh);
        themTraDao(monHomNay);
        System.out.println("Món hôm nay: " + monHomNay.size() + " món, tổng " + tongTien(monHomNay));

        // Type erasure: lúc chạy, tham số kiểu đã bị xóa, hai danh sách này cùng một class.
        List<String> chuoi = new ArrayList<>();
        List<Long> so = new ArrayList<>();
        System.out.println("ArrayList<String> và ArrayList<Long> cùng class lúc chạy: " + (chuoi.getClass() == so.getClass()));
    }
}
