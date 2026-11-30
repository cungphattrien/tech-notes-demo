package vn.moc.donhang.thunghiem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.stream.Stream;

// Path và Files: đường dẫn, ghi vào thư mục chưa có, tạo thư mục, đọc lại, đếm dòng bằng Files.lines.
public class ThuNio {

    public static void main(String[] args) throws IOException {
        Path file = Path.of("du-lieu", "so-don", "2026-12-12.txt");
        System.out.println("đường dẫn:      " + file);
        System.out.println("tên file:       " + file.getFileName());
        System.out.println("thư mục cha:    " + file.getParent());
        System.out.println("tuyệt đối có .. " + Path.of("du-lieu/so-don/../ca-sang.txt").toAbsolutePath());
        System.out.println("sau normalize:  " + Path.of("du-lieu/so-don/../ca-sang.txt").normalize());

        try {
            Files.writeString(file, "Lan;tra-dao:2;PAID\n");
        } catch (NoSuchFileException e) {
            System.out.println("ghi lần 1 lỗi:  " + e);
        }

        Files.createDirectories(file.getParent());
        Files.writeString(file, "Lan;tra-dao:2;PAID\nHùng;ca-phe-sua:1;DONE\n");
        System.out.println("ghi lần 2:      " + Files.size(file) + " byte");
        System.out.println("đọc lại:        " + Files.readString(file).strip().replace("\n", " | "));

        // Files.lines đọc dần từng dòng, không nạp cả file vào bộ nhớ. Nó giữ file mở: phải đóng bằng try-with-resources.
        try (Stream<String> dong = Files.lines(file)) {
            System.out.println("số dòng:        " + dong.count());
        }
    }
}
