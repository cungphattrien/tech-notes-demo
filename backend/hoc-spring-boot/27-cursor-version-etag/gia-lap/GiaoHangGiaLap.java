import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// Dịch vụ giao hàng GIẢ LẬP cho bài RestClient (không phải dịch vụ thật nào). Chạy: java gia-lap/GiaoHangGiaLap.java [tùy chọn]
//   --cham-ms=N        mỗi yêu cầu chờ N ms rồi mới trả lời (mặc định 200)
//   --loi-dau=N        N yêu cầu đầu tiên trả 503 Service Unavailable (mặc định 0)
//   --ho-tro-khoa=false  bỏ qua header Idempotency-Key (mặc định true: cùng khóa thì trả lại chuyến đã tạo)
// POST /chuyen  {"orderId":1207,"diaChi":"..."}  ->  201 {"maChuyen":"C-1","phiShip":18000}
public class GiaoHangGiaLap {

    public static void main(String[] args) throws IOException {
        long chamMs = so(args, "--cham-ms=", 200);
        long loiDau = so(args, "--loi-dau=", 0);
        boolean hoTroKhoa = !String.join(" ", args).contains("--ho-tro-khoa=false");
        AtomicInteger soYeuCau = new AtomicInteger();
        AtomicInteger soChuyen = new AtomicInteger();
        Map<String, String> theoKhoa = new ConcurrentHashMap<>();

        HttpServer server = HttpServer.create(new InetSocketAddress(9090), 0);
        server.createContext("/chuyen", ex -> {
            int lan = soYeuCau.incrementAndGet();
            String khoa = ex.getRequestHeaders().getFirst("Idempotency-Key");
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            ngu(chamMs);
            if (lan <= loiDau) {
                System.out.println("yêu cầu #" + lan + " -> 503");
                tra(ex, 503, "{\"loi\":\"bao tri\"}");
                return;
            }
            String json;
            if (hoTroKhoa && khoa != null && theoKhoa.containsKey(khoa)) {
                json = theoKhoa.get(khoa);
                System.out.println("yêu cầu #" + lan + " khóa " + khoa + " -> đã có, trả lại " + json);
            } else {
                int ma = soChuyen.incrementAndGet();
                json = "{\"maChuyen\":\"C-" + ma + "\",\"phiShip\":18000}";
                if (hoTroKhoa && khoa != null) {
                    theoKhoa.put(khoa, json);
                }
                System.out.println("yêu cầu #" + lan + " khóa " + khoa + " " + body + " -> TẠO CHUYẾN C-" + ma);
            }
            tra(ex, 201, json);
        });
        server.start();
        System.out.println("Dịch vụ giao hàng giả lập ở cổng 9090: chậm " + chamMs + " ms, " + loiDau + " lần 503 đầu, hỗ trợ khóa: " + hoTroKhoa);
    }

    static void tra(HttpExchange ex, int ma, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(ma, b.length);
        ex.getResponseBody().write(b);
        ex.close();
    }

    static long so(String[] args, String ten, long macDinh) {
        for (String a : args) {
            if (a.startsWith(ten)) {
                return Long.parseLong(a.substring(ten.length()));
            }
        }
        return macDinh;
    }

    static void ngu(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
