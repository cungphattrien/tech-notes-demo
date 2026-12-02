import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

// Máy chủ HTTP nhỏ thay cho order-api, để tập này thử lệnh Linux mà chưa cần Spring Boot.
// GET /health      -> "ok"
// GET /don/{id}    -> thông tin đơn; đơn số 13 cố ý gây lỗi để có dòng ERROR trong log
// Cổng đọc từ biến môi trường PORT (mặc định 8080). Khi nhận SIGTERM thì in log rồi đóng êm.
public class MayChuMoc {

    public static void main(String[] args) throws IOException {
        int cong = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(cong), 0);

        server.createContext("/health", ex -> traVe(ex, 200, "ok"));
        server.createContext("/don/", ex -> {
            String id = ex.getRequestURI().getPath().substring("/don/".length());
            if (id.equals("13")) {
                ghiLog("ERROR", "GET /don/13 -> 500 Không đọc được đơn 13");
                traVe(ex, 500, "loi");
            } else if (id.matches("[0-9]+") && Integer.parseInt(id) <= 20) {
                ghiLog("INFO", "GET /don/" + id + " -> 200");
                traVe(ex, 200, "don " + id);
            } else {
                ghiLog("WARN", "GET /don/" + id + " -> 404 không có đơn này");
                traVe(ex, 404, "khong co");
            }
        });
        server.start();
        ghiLog("INFO", "Máy chủ Mộc chạy ở cổng " + cong + ", PID " + ProcessHandle.current().pid());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            ghiLog("INFO", "Nhận tín hiệu tắt, đang đóng kết nối...");
            server.stop(1);
            ghiLog("INFO", "Đã đóng êm");
        }));
    }

    private static void traVe(com.sun.net.httpserver.HttpExchange ex, int ma, String noiDung) throws IOException {
        byte[] byteTraVe = noiDung.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(ma, byteTraVe.length);
        ex.getResponseBody().write(byteTraVe);
        ex.close();
    }

    private static void ghiLog(String muc, String thongBao) {
        System.out.println(LocalTime.now().truncatedTo(ChronoUnit.SECONDS) + " " + muc + " " + thongBao);
    }
}
