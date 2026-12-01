package vn.moc.donhang;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LongSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

// Sổ đơn trong ngày của quán: nhận đơn và cấp mã, tra theo mã, hàng chờ pha chế, thống kê cuối ngày.
// An toàn khi nhiều luồng dùng chung (quầy thu ngân và trang đặt món): mọi method public đều synchronized,
// tức dùng chung MỘT khóa là chính đối tượng sổ. "Cấp mã, cất vào map, đưa vào hàng chờ" là một bước liền,
// không luồng nào thấy sổ ở trạng thái nửa chừng (xem bài đa luồng).
// Mỗi việc dùng một loại collection, chọn theo cách nó được dùng (xem bài Collections).
public class SoDonTrongNgay {

    // Map: tra theo mã. LinkedHashMap thay vì HashMap để duyệt theo đúng thứ tự nhận đơn.
    private final Map<Long, Order> theoMa = new LinkedHashMap<>();
    // Deque dùng như hàng đợi: đơn nhận trước được pha trước (thêm ở cuối, lấy ở đầu).
    private final Deque<Long> choPhaChe = new ArrayDeque<>();
    private long maTiepTheo = 1;
    // Đồng hồ để ghi giờ đặt. Test truyền đồng hồ cố định; chương trình thật dùng đồng hồ hệ thống.
    private final Clock dongHo;

    public SoDonTrongNgay() {
        this(Clock.systemUTC());
    }

    public SoDonTrongNgay(Clock dongHo) {
        this.dongHo = dongHo;
    }

    // Cấp mã mới (không bao giờ dùng lại mã cũ, kể cả khi đơn bị hủy), rồi đưa vào hàng chờ.
    public synchronized long nhan(Order don) {
        long ma = maTiepTheo++;
        don.ghiGioDat(dongHo.instant());          // đơn đọc lại từ file đã có giờ thì giữ nguyên
        theoMa.put(ma, don);
        choPhaChe.addLast(ma);
        return ma;
    }

    // Optional thay cho null: kiểu trả về nói thẳng "có thể không có đơn", người gọi buộc phải xử lý.
    public synchronized Optional<Order> tim(long ma) {
        return Optional.ofNullable(theoMa.get(ma));
    }

    public synchronized boolean huy(long ma) {
        choPhaChe.remove(ma);
        return theoMa.remove(ma) != null;
    }

    // Mã đơn tiếp theo cần pha; rỗng khi hàng chờ đã hết.
    public synchronized Optional<Long> phaTiep() {
        return Optional.ofNullable(choPhaChe.pollFirst());
    }

    public synchronized int soDonChoPha() {
        return choPhaChe.size();
    }

    public synchronized int soDon() {
        return theoMa.size();
    }

    // Mọi đơn của một khách, theo thứ tự đặt. "lan" và "Lan" là cùng một khách (ChuanHoa.khoaSoSanh).
    // Stream: "lấy các đơn, giữ đơn của khách này, gom thành List". Cùng kết quả với vòng for của bài Collections.
    public synchronized List<Order> donCua(String tenKhach) {
        String khoa = ChuanHoa.khoaSoSanh(tenKhach);
        return theoMa.values().stream()
                .filter(don -> ChuanHoa.khoaSoSanh(don.getCustomerName()).equals(khoa))
                .toList();
    }

    // Khách đã tới trong ngày, mỗi người một lần, theo thứ tự tới lần đầu.
    // Khóa của Map là khóa so sánh, giá trị là tên như khách gõ ở đơn đầu tiên.
    // toMap với hàm gộp (a, b) -> a: hai đơn cùng khách thì giữ tên ở đơn đầu tiên.
    // Thiếu hàm gộp, khách thứ hai trùng khóa làm toMap ném IllegalStateException (xem bài Stream).
    public synchronized Set<String> khachTrongNgay() {
        Map<String, String> theoKhoa = theoMa.values().stream()
                .collect(Collectors.toMap(
                        don -> ChuanHoa.khoaSoSanh(don.getCustomerName()),
                        Order::getCustomerName,
                        (dauTien, sau) -> dauTien,
                        LinkedHashMap::new));
        return new LinkedHashSet<>(theoKhoa.values());
    }

    // Tổng số lượng bán của từng món (theo mô tả trên phiếu), theo thứ tự món xuất hiện lần đầu.
    public synchronized Map<String, Integer> soLuongTheoMon() {
        return demMon().tatCa();
    }

    private BoDem<String> demMon() {
        BoDem<String> dem = new BoDem<>();
        for (Order don : theoMa.values()) {
            for (OrderLine dong : don.getLines()) {
                dem.them(dong.getItemName(), dong.getQuantity());
            }
        }
        return dem;
    }

    // Mỗi combo (tập các món trong một đơn, không kể thứ tự gọi) xuất hiện trong bao nhiêu đơn.
    // Khóa là Set.copyOf(...): bất biến, nên không ai sửa được khóa sau khi nó đã vào map (xem bài HashMap).
    // Set chứ không phải List: "trà đào, bánh" và "bánh, trà đào" là cùng một combo.
    public synchronized Map<Set<String>, Integer> demTheoCombo() {
        BoDem<Set<String>> dem = new BoDem<>();
        for (Order don : theoMa.values()) {
            Set<String> mon = new HashSet<>();
            for (OrderLine dong : don.getLines()) {
                mon.add(dong.getItemName());
            }
            if (!mon.isEmpty()) {
                dem.them(Set.copyOf(mon));
            }
        }
        return dem.tatCa();
    }

    // n món bán nhiều nhất (BoDem lo phần sắp xếp). Trả record MonBanChay thay cho Map.Entry<String, Integer>:
    // đọc mon.ten() và mon.soLuong() rõ nghĩa hơn getKey() và getValue().
    public synchronized List<MonBanChay> banChayNhat(int n) {
        return demMon().nhieuNhat(n).stream()
                .map(cap -> new MonBanChay(cap.getKey(), cap.getValue()))
                .toList();
    }

    // n combo xuất hiện trong nhiều đơn nhất.
    public synchronized List<ComboBanChay> comboPhoBien(int n) {
        BoDem<Set<String>> dem = new BoDem<>();
        demTheoCombo().forEach(dem::them);
        return dem.nhieuNhat(n).stream()
                .map(cap -> new ComboBanChay(cap.getKey(), cap.getValue()))
                .toList();
    }

    // Số đơn ở mỗi trạng thái. EnumMap: Map chuyên cho khóa là enum, duyệt theo thứ tự khai báo
    // NEW, PAID, DONE, CANCELLED, và mọi trạng thái đều có mặt (kể cả khi bằng 0).
    // groupingBy chỉ tạo nhóm cho trạng thái CÓ đơn, nên trạng thái không có đơn phải tự thêm số 0.
    public synchronized Map<OrderStatus, Long> demTheoTrangThai() {
        Map<OrderStatus, Long> dem = theoMa.values().stream()
                .collect(Collectors.groupingBy(Order::getStatus,
                        () -> new EnumMap<>(OrderStatus.class),
                        Collectors.counting()));
        for (OrderStatus s : OrderStatus.values()) {
            dem.putIfAbsent(s, 0L);
        }
        return dem;
    }

    // Doanh thu trong ngày: tổng số tiền phải trả của các đơn đã thu tiền (PAID, DONE).
    public synchronized long doanhThu() {
        return theoMa.values().stream()
                .filter(don -> don.getStatus().daThuTien())
                .mapToLong(Order::phaiTra)
                .sum();
    }

    // Doanh thu từng ngày, ngày tính theo múi giờ vungGio (với quán Mộc là Asia/Ho_Chi_Minh).
    // Cùng một Instant có thể là hai ngày khác nhau ở hai múi giờ: 23:30 ngày 13 ở Việt Nam là 16:30 ngày 13 UTC,
    // còn 00:30 ngày 14 ở Việt Nam là 17:30 ngày 13 UTC. TreeMap: các ngày theo thứ tự.
    public synchronized Map<LocalDate, Long> doanhThuTheoNgay(ZoneId vungGio) {
        return theoMa.values().stream()
                .filter(don -> don.getStatus().daThuTien() && don.getDatLuc() != null)
                .collect(Collectors.groupingBy(don -> LocalDate.ofInstant(don.getDatLuc(), vungGio),
                        TreeMap::new, Collectors.summingLong(Order::phaiTra)));
    }

    // Đơn mới (chưa trả tiền) đã chờ lâu hơn choToiDa: quầy cần gọi lại khách.
    // So hai Instant, không cần biết múi giờ: "15 phút" ở đâu cũng là 15 phút.
    public synchronized List<Order> donChoQua(Duration choToiDa) {
        Instant moc = dongHo.instant().minus(choToiDa);
        return theoMa.values().stream()
                .filter(don -> don.getStatus() == OrderStatus.NEW && don.getDatLuc() != null)
                .filter(don -> don.getDatLuc().isBefore(moc))
                .toList();
    }

    // Số đơn, nhỏ nhất, lớn nhất, trung bình của các đơn đã thu tiền, trong một lần duyệt.
    public synchronized LongSummaryStatistics thongKeDonDaThu() {
        return theoMa.values().stream()
                .filter(don -> don.getStatus().daThuTien())
                .mapToLong(Order::phaiTra)
                .summaryStatistics();
    }

    // Khách chi nhiều nhất (theo đơn đã thu tiền). Rỗng nếu chưa có đơn nào thu tiền.
    public synchronized Optional<KhachChiTieu> khachChiNhieuNhat() {
        return theoMa.values().stream()
                .filter(don -> don.getStatus().daThuTien())
                .collect(Collectors.groupingBy(don -> ChuanHoa.khoaSoSanh(don.getCustomerName()),
                        Collectors.summingLong(Order::phaiTra)))
                .entrySet().stream()
                .map(cap -> new KhachChiTieu(cap.getKey(), cap.getValue()))
                .max(Comparator.comparingLong(KhachChiTieu::tongTien));
    }

    // Chốt sổ cuối ngày: trả về mọi đơn trong sổ (để lưu ra file, tính báo cáo) rồi XÓA chúng khỏi sổ.
    // Thiếu bước này, sổ giữ mọi đơn từ ngày đầu tiên, và chương trình chạy đủ lâu sẽ hết bộ nhớ (bài JVM).
    // Mã đơn vẫn tăng tiếp, không quay về 1, để mã của ngày mới không trùng mã của các ngày đã lưu.
    public synchronized List<Order> chotNgay() {
        List<Order> caNgay = List.copyOf(theoMa.values());
        theoMa.clear();
        choPhaChe.clear();
        return caNgay;
    }

    // Cuối ngày bỏ các đơn rỗng (khách mở đơn rồi không gọi món). Trả về số đơn đã bỏ.
    // removeIf thay cho vòng for-each có remove bên trong (vòng đó ném ConcurrentModificationException).
    public synchronized int boDonRong() {
        int truoc = theoMa.size();
        theoMa.values().removeIf(don -> don.getLines().isEmpty());
        choPhaChe.removeIf(ma -> !theoMa.containsKey(ma));
        return truoc - theoMa.size();
    }
}
