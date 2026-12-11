import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

// A small HTTP server standing in for order-api, so this part can try Linux commands without Spring Boot yet.
// GET /health      -> "ok"
// GET /orders/{id} -> order information; order number 13 fails on purpose so the log has an ERROR line
// The port is read from the environment variable PORT (default 8080). On SIGTERM it logs, then closes gracefully.
public class MocServer {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/health", ex -> reply(ex, 200, "ok"));
        server.createContext("/orders/", ex -> {
            String id = ex.getRequestURI().getPath().substring("/orders/".length());
            if (id.equals("13")) {
                log("ERROR", "GET /orders/13 -> 500 Could not read order 13");
                reply(ex, 500, "error");
            } else if (id.matches("[0-9]+") && Integer.parseInt(id) <= 20) {
                log("INFO", "GET /orders/" + id + " -> 200");
                reply(ex, 200, "order " + id);
            } else {
                log("WARN", "GET /orders/" + id + " -> 404 no such order");
                reply(ex, 404, "not found");
            }
        });
        server.start();
        log("INFO", "Moc server running on port " + port + ", PID " + ProcessHandle.current().pid());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log("INFO", "Received the stop signal, closing connections...");
            server.stop(1);
            log("INFO", "Closed gracefully");
        }));
    }

    private static void reply(com.sun.net.httpserver.HttpExchange ex, int status, String content) throws IOException {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private static void log(String level, String message) {
        System.out.println(LocalTime.now().truncatedTo(ChronoUnit.SECONDS) + " " + level + " " + message);
    }
}
