package vn.moc.donhang.thunghiem;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import tools.jackson.core.JacksonException;
import vn.moc.donhang.LuuDon;
import vn.moc.donhang.Order;
import vn.moc.donhang.ThucDon;

// Lỗi giữa lúc đang ghi file: ghi thẳng lên file thật thì mất cả bản cũ; ghi vào file tạm rồi đổi tên thì không.
public class ThuGhiDoDang {

    public static void main(String[] args) throws IOException {
        ThucDon thucDon = ThucDon.cuaQuanMoc();
        LuuDon luu = new LuuDon();
        Path file = Path.of("du-lieu", "so-don", "do-dang.json");

        Order lan = new Order("Lan");
        lan.themMon(thucDon.goi("tra-dao"), 2);
        Order hung = new Order("Hùng");
        hung.themMon(thucDon.goi("ca-phe-sua"), 1);
        String json = luu.mapper().writeValueAsString(List.of(LuuDon.sangJson(lan), LuuDon.sangJson(hung)));

        System.out.println("1) Ghi thẳng lên file thật:");
        luu.ghi(List.of(lan), file);                                  // bản đúng của lần lưu trước: 1 đơn
        System.out.println("  trước: " + Files.size(file) + " byte, đọc được " + luu.doc(file).size() + " đơn");
        try (BufferedWriter w = Files.newBufferedWriter(file)) {      // mở file là xóa sạch nội dung cũ
            w.write(json, 0, json.length() / 2);
            throw new IllegalStateException("mất điện giữa chừng");    // giả lập: mất điện, hết đĩa...
        } catch (IllegalStateException e) {
            System.out.println("  lưu lỗi: " + e.getMessage());
        }
        System.out.println("  sau:   " + Files.size(file) + " byte");
        try {
            luu.doc(file);
        } catch (JacksonException e) {
            System.out.println("  đọc lại: " + e.getClass().getSimpleName());
        }

        System.out.println("2) Ghi vào file tạm, xong mới đổi tên (cách của LuuDon.ghi):");
        luu.ghi(List.of(lan), file);
        System.out.println("  trước: " + Files.size(file) + " byte, đọc được " + luu.doc(file).size() + " đơn");
        Path tam = Files.createTempFile(file.toAbsolutePath().getParent(), "do-dang.json", ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tam)) {
            w.write(json, 0, json.length() / 2);
            throw new IllegalStateException("mất điện giữa chừng");
        } catch (IllegalStateException e) {
            System.out.println("  lưu lỗi: " + e.getMessage() + ", chưa tới bước đổi tên");
        } finally {
            Files.deleteIfExists(tam);
        }
        System.out.println("  sau:   " + Files.size(file) + " byte, đọc được " + luu.doc(file).size() + " đơn");

        // Khi ghi xong hết thì mới đổi tên. ATOMIC_MOVE: hệ điều hành đổi trong một bước, người đọc file
        // chỉ thấy bản cũ hoặc bản mới, không bao giờ thấy nửa chừng.
        Path tam2 = Files.createTempFile(file.toAbsolutePath().getParent(), "do-dang.json", ".tmp");
        Files.writeString(tam2, json);
        Files.move(tam2, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        System.out.println("  lưu lại thành công: " + Files.size(file) + " byte, đọc được " + luu.doc(file).size() + " đơn");
    }
}
