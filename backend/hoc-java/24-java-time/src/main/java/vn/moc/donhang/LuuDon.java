package vn.moc.donhang;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

// Lưu sổ đơn ra file JSON và đọc lại. Đổi Order <-> DonJson ở đây, Jackson chỉ làm việc với record.
public class LuuDon {

    // JsonMapper tạo một lần rồi dùng lại: tạo mới mỗi lần gọi rất tốn. Nó an toàn khi dùng từ nhiều luồng.
    // INDENT_OUTPUT: xuống dòng, thụt lề, để người mở file đọc được.
    private final JsonMapper mapper = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build();

    // Ghi an toàn: ghi hết vào một file tạm cùng thư mục, rồi mới đổi tên thành file thật.
    // Lỗi giữa chừng (exception, mất điện) chỉ làm hỏng file tạm; file cũ vẫn còn nguyên.
    public void ghi(List<Order> don, Path file) throws IOException {
        Path thuMuc = file.toAbsolutePath().getParent();
        Files.createDirectories(thuMuc);                       // tạo cả cây thư mục nếu chưa có
        Path tam = Files.createTempFile(thuMuc, file.getFileName().toString(), ".tmp");
        try {
            String json = mapper.writeValueAsString(don.stream().map(LuuDon::sangJson).toList());
            Files.writeString(tam, json);                       // mặc định UTF-8
            Files.move(tam, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(tam);                          // thành công thì tam đã thành file thật
        }
    }

    // Đọc lại. IOException: không đọc được file. JacksonException (unchecked ở Jackson 3): file không phải JSON
    // đúng dạng. Cả hai đi lên cho người gọi quyết định.
    public List<Order> doc(Path file) throws IOException {
        String json = Files.readString(file);
        List<DonJson> ds = mapper.readValue(json, new TypeReference<List<DonJson>>() { });
        List<Order> ketQua = new ArrayList<>();
        for (DonJson d : ds) {
            ketQua.add(tuJson(d));
        }
        return ketQua;
    }

    public static DonJson sangJson(Order don) {
        List<DongJson> dong = don.getLines().stream()
                .map(l -> new DongJson(l.getMa(), l.getItemName(), l.getQuantity(), l.getUnitPrice(), l.isDuocGiamGia()))
                .toList();
        return new DonJson(don.getCustomerName(), don.getStatus(), don.getDiaChiGiao(), don.getSoDienThoai(),
                don.getGhiChu(), dong, don.getDatLuc());
    }

    // Dựng lại Order qua đúng các cửa của nó (Builder, themMon, diToi), nên mọi kiểm tra của Order vẫn chạy.
    public static Order tuJson(DonJson d) {
        Order.Builder b = Order.choKhach(d.khach());
        if (d.diaChiGiao() != null) {
            b.diaChiGiao(d.diaChiGiao());
        }
        if (d.soDienThoai() != null) {
            b.soDienThoai(d.soDienThoai());
        }
        if (d.ghiChu() != null) {
            b.ghiChu(d.ghiChu());
        }
        Order don = b.tao();
        for (DongJson l : d.dong()) {
            don.themMon(new MonDaLuu(l.ma(), l.ten(), l.donGia(), l.duocGiamGia()), l.soLuong());
        }
        don.diToi(d.trangThai());
        if (d.datLuc() != null) {
            don.ghiGioDat(d.datLuc());
        }
        return don;
    }

    public JsonMapper mapper() {
        return mapper;
    }
}
