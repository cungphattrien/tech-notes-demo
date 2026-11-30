package vn.moc.donhang;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Nhập đơn từ file mà quầy thu ngân xuất ra cuối ca. Mỗi dòng một đơn:
//   tên khách;mã món:số lượng,mã món:số lượng;trạng thái
//   Lan;tra-dao:2,banh-mi-que:1;PAID
// Dòng trống và dòng bắt đầu bằng # được bỏ qua.
public class NhapDon {

    private final ThucDon thucDon;

    public NhapDon(ThucDon thucDon) {
        this.thucDon = thucDon;
    }

    // Đọc cả file. IOException (file không có, không đọc được) KHÔNG bắt ở đây: NhapDon không biết
    // phải làm gì khi mất file, nên khai báo throws để người gọi (màn hình, lệnh chạy) quyết định.
    // try-with-resources: reader luôn được đóng khi ra khỏi khối, kể cả khi có exception.
    public KetQuaNhap nhapFile(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {   // mặc định đọc UTF-8
            return nhap(reader);
        }
    }

    public KetQuaNhap nhap(BufferedReader reader) throws IOException {
        List<Order> donHopLe = new ArrayList<>();
        List<DongLoi> dongLoi = new ArrayList<>();
        String dong;
        int soDong = 0;
        // Vòng while thay cho stream: cần số dòng, và docDong ném checked exception (lambda không ném được).
        while ((dong = reader.readLine()) != null) {
            soDong++;
            if (dong.isBlank() || dong.startsWith("#")) {
                continue;
            }
            try {
                donHopLe.add(docDong(dong, soDong));
            } catch (DongDonLoiException e) {
                // Bắt ĐÚNG loại mình xử lý được: ghi lại dòng lỗi rồi đọc tiếp dòng sau.
                dongLoi.add(new DongLoi(e.getSoDong(), e.getNoiDung(), e.getMessage()));
            }
        }
        return new KetQuaNhap(donHopLe, dongLoi);
    }

    // Đọc một dòng thành một Order. Mọi lỗi dữ liệu đều được đổi thành DongDonLoiException kèm số dòng.
    public Order docDong(String dong, int soDong) throws DongDonLoiException {
        String[] phan = dong.split(";", -1);
        if (phan.length != 3) {
            throw new DongDonLoiException(soDong, dong, "cần 3 phần cách nhau bởi dấu ; nhưng có " + phan.length);
        }
        try {
            Order don = new Order(phan[0]);
            for (String mon : phan[1].split(",")) {
                String[] maVaSo = mon.split(":");
                if (maVaSo.length != 2) {
                    throw new DongDonLoiException(soDong, dong, "món '" + mon + "' phải có dạng mã:số lượng");
                }
                don.themMon(thucDon.goi(maVaSo[0].strip()), Integer.parseInt(maVaSo[1].strip()));
            }
            chuyenToi(don, OrderStatus.valueOf(phan[2].strip()));
            return don;
        } catch (IllegalArgumentException e) {
            // NumberFormatException ("hai"), mã món lạ, số lượng 0, tên trống, trạng thái gõ sai:
            // tất cả đều là IllegalArgumentException (NumberFormatException là lớp con của nó).
            throw new DongDonLoiException(soDong, dong, e.getMessage(), e);
        }
    }

    // Đơn mới tạo luôn ở NEW; đi theo đúng luật của OrderStatus tới trạng thái ghi trong file.
    private static void chuyenToi(Order don, OrderStatus dich) {
        switch (dich) {
            case NEW -> { }
            case PAID -> don.chuyenSang(OrderStatus.PAID);
            case DONE -> {
                don.chuyenSang(OrderStatus.PAID);
                don.chuyenSang(OrderStatus.DONE);
            }
            case CANCELLED -> don.chuyenSang(OrderStatus.CANCELLED);
        }
    }
}
