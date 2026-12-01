package vn.moc.donhang.thunghiem;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Bảng mã: chữ "Hùng" là các byte khác nhau tùy bảng mã, và đọc sai bảng mã là hỏng dữ liệu.
public class ThuBangMa {

    public static void main(String[] args) throws IOException {
        // 1) File từ một máy tính tiền cũ, ghi bằng bảng mã windows-1258 thay vì UTF-8.
        Charset win1258 = Charset.forName("windows-1258");
        Path mayCu = Path.of("du-lieu", "may-cu.txt");
        Files.writeString(mayCu, "Hùng;ca-phe-sua:1;DONE\n", win1258);

        System.out.println("byte của Hùng trong UTF-8:        " + hex("Hùng".getBytes(StandardCharsets.UTF_8)));
        System.out.println("byte của Hùng trong windows-1258: " + hex("Hùng".getBytes(win1258)));
        try {
            Files.readString(mayCu);                                 // mặc định UTF-8
        } catch (IOException e) {
            System.out.println("đọc như UTF-8:          " + e);
        }
        System.out.println("đọc đúng windows-1258:  " + Files.readString(mayCu, win1258).strip());

        // 2) File CSV lưu từ Excel bằng "CSV UTF-8": có thêm 3 byte BOM (EF BB BF) ở đầu file.
        Path excel = Path.of("du-lieu", "tu-excel.txt");
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] noiDung = "Lan;tra-dao:2;PAID\n".getBytes(StandardCharsets.UTF_8);
        byte[] tatCa = new byte[bom.length + noiDung.length];
        System.arraycopy(bom, 0, tatCa, 0, bom.length);
        System.arraycopy(noiDung, 0, tatCa, bom.length, noiDung.length);
        Files.write(excel, tatCa);

        List<String> dong = Files.readAllLines(excel);
        String ten = dong.get(0).split(";")[0];
        System.out.println("tên khách đọc được:     \"" + ten + "\", dài " + ten.length() + " ký tự");
        System.out.println("bằng \"Lan\"?             " + ten.equals("Lan"));
        System.out.println("ký tự đầu:              U+" + String.format("%04X", (int) ten.charAt(0)));
    }

    static String hex(byte[] b) {
        StringBuilder s = new StringBuilder();
        for (byte x : b) {
            s.append(String.format("%02X ", x));
        }
        return s.toString().strip();
    }
}
