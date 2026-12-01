package vn.moc.orderapi;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Con trỏ phân trang: "đơn cuối của trang trước có id bao nhiêu". Client chỉ thấy một chuỗi đục, không nên
// tự ghép hay đoán nội dung; nhờ vậy sau này đổi cách tính (thêm created_at, thêm bộ lọc) mà không làm hỏng client.
// Mã hóa base64 chỉ để chuỗi nhìn như hộp đen. Nó không phải bảo mật: ai giải base64 cũng đọc được.
public final class ConTro {

    private static final String TIEN_TO = "id:";

    private ConTro() {
    }

    public static String ma(long idCuoi) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString((TIEN_TO + idCuoi).getBytes(StandardCharsets.UTF_8));
    }

    public static long giaiMa(String conTro) {
        try {
            String chu = new String(Base64.getUrlDecoder().decode(conTro), StandardCharsets.UTF_8);
            if (chu.startsWith(TIEN_TO)) {
                return Long.parseLong(chu.substring(TIEN_TO.length()));
            }
        } catch (IllegalArgumentException e) {
            // rơi xuống lỗi 400 bên dưới (NumberFormatException cũng là IllegalArgumentException)
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Con trỏ 'sau' không hợp lệ");
    }
}
