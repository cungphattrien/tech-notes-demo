package vn.moc.donhang;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Bộ đếm dùng chung cho mọi kiểu khóa: món (String), combo (Set<String>), trạng thái đơn...
// K là tham số kiểu: người dùng chọn K khi tạo, ví dụ new BoDem<String>(), và trình biên dịch
// kiểm mọi lời gọi them(...) có đúng kiểu K không.
public class BoDem<K> {

    // Giữ thứ tự khóa xuất hiện lần đầu, như các thống kê của bài Collections.
    private final Map<K, Integer> dem = new LinkedHashMap<>();

    public void them(K khoa, int soLuong) {
        dem.merge(khoa, soLuong, Integer::sum);
    }

    public void them(K khoa) {
        them(khoa, 1);
    }

    // 0 nếu chưa từng đếm khóa này.
    public int cua(K khoa) {
        return dem.getOrDefault(khoa, 0);
    }

    // Bản chỉ đọc: bên ngoài xem được nhưng không sửa số đếm.
    public Map<K, Integer> tatCa() {
        return Collections.unmodifiableMap(dem);
    }

    // n khóa đếm được nhiều nhất; bằng nhau thì giữ thứ tự xuất hiện (List.sort là sắp xếp ổn định).
    public List<Map.Entry<K, Integer>> nhieuNhat(int n) {
        List<Map.Entry<K, Integer>> cap = new ArrayList<>(dem.entrySet());
        cap.sort(Map.Entry.<K, Integer>comparingByValue(Comparator.reverseOrder()));
        return List.copyOf(cap.subList(0, Math.min(n, cap.size())));
    }
}
