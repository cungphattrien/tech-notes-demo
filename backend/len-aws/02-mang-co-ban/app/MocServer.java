import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

// The smallest HTTP server possible: GET /health returns "ok". The port is read from the environment variable PORT (default 8080).
public class MocServer {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", ex -> {
            byte[] content = "ok".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, content.length);
            ex.getResponseBody().write(content);
            ex.close();
        });
        server.start();
        System.out.println("Moc server running on port " + port);
    }
}
