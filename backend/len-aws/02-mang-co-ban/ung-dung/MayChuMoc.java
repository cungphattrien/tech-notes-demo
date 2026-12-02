import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

// Máy chủ HTTP nhỏ nhất có thể: GET /health trả "ok". Cổng đọc từ biến môi trường PORT (mặc định 8080).
public class MayChuMoc {

    public static void main(String[] args) throws IOException {
        int cong = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(cong), 0);
        server.createContext("/health", ex -> {
            byte[] noiDung = "ok".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, noiDung.length);
            ex.getResponseBody().write(noiDung);
            ex.close();
        });
        server.start();
        System.out.println("Máy chủ Mộc chạy ở cổng " + cong);
    }
}
