package vn.moc.donhang.thunghiem;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import vn.moc.donhang.DongDonLoiException;
import vn.moc.donhang.DongLoi;
import vn.moc.donhang.KetQuaNhap;
import vn.moc.donhang.NhapDon;
import vn.moc.donhang.Order;
import vn.moc.donhang.ThucDon;

// Nhập file đơn ca sáng bằng NhapDon: dòng đúng thành đơn, dòng sai thành danh sách lỗi kèm số dòng.
public class ThuNhapCa {

    public static void main(String[] args) {
        NhapDon nhapDon = new NhapDon(ThucDon.cuaQuanMoc());

        try {
            KetQuaNhap kq = nhapDon.nhapFile(Path.of("du-lieu/ca-sang.txt"));
            System.out.println("Nhập được " + kq.donHopLe().size() + " đơn:");
            for (Order don : kq.donHopLe()) {
                System.out.printf("  %-5s %-10s %,d đồng%n", don.getCustomerName(), don.getStatus(), don.phaiTra());
            }
            System.out.println(kq.dongLoi().size() + " dòng lỗi:");
            for (DongLoi loi : kq.dongLoi()) {
                System.out.println("  " + loi.lyDo() + "   <- " + loi.noiDung());
            }
        } catch (IOException e) {
            System.out.println("Không đọc được file: " + e);
        }

        // File chưa có (ca chiều chưa xuất): IOException cụ thể là NoSuchFileException.
        try {
            nhapDon.nhapFile(Path.of("du-lieu/ca-chieu.txt"));
        } catch (NoSuchFileException e) {
            System.out.println("Chưa có file: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Không đọc được file: " + e);
        }

        // Exception có cause: stack trace có thêm phần "Caused by" chỉ tới chỗ sai gốc.
        try {
            nhapDon.docDong("Mai;bac-xiu:hai;PAID", 4);
        } catch (DongDonLoiException e) {
            e.printStackTrace(System.out);
        }
    }
}
