import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// A FAKE delivery service for the RestClient lesson (not any real service). Run: java fake/FakeDelivery.java [options]
//   --slow-ms=N        every request waits N ms before answering (default 200)
//   --fail-first=N     the first N requests return 503 Service Unavailable (default 0)
//   --support-key=false  ignore the Idempotency-Key header (default true: the same key returns the shipment already created)
// POST /chuyen  {"orderId":1207,"address":"..."}  ->  201 {"shipmentCode":"C-1","shippingFee":18000}
public class FakeDelivery {

    public static void main(String[] args) throws IOException {
        long slowMs = so(args, "--slow-ms=", 200);
        long failFirst = so(args, "--fail-first=", 0);
        boolean supportsKey = !String.join(" ", args).contains("--support-key=false");
        AtomicInteger requestCount = new AtomicInteger();
        AtomicInteger shipmentCount = new AtomicInteger();
        Map<String, String> byKey = new ConcurrentHashMap<>();

        HttpServer server = HttpServer.create(new InetSocketAddress(9090), 0);
        server.createContext("/shipments", ex -> {
            int attempt = requestCount.incrementAndGet();
            String key = ex.getRequestHeaders().getFirst("Idempotency-Key");
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            sleep(slowMs);
            if (attempt <= failFirst) {
                System.out.println("request #" + attempt + " -> 503");
                returns(ex, 503, "{\"error\":\"maintenance\"}");
                return;
            }
            String json;
            if (supportsKey && key != null && byKey.containsKey(key)) {
                json = byKey.get(key);
                System.out.println("request #" + attempt + " key " + key + " -> already exists, returning " + json);
            } else {
                int ma = shipmentCount.incrementAndGet();
                json = "{\"shipmentCode\":\"C-" + ma + "\",\"shippingFee\":18000}";
                if (supportsKey && key != null) {
                    byKey.put(key, json);
                }
                System.out.println("request #" + attempt + " key " + key + " " + body + " -> CREATE SHIPMENT C-" + ma);
            }
            returns(ex, 201, json);
        });
        server.start();
        System.out.println("Fake delivery service on port 9090: slow " + slowMs + " ms, " + failFirst + " first 503 responses, key support: " + supportsKey);
    }

    static void returns(HttpExchange ex, int ma, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(ma, b.length);
        ex.getResponseBody().write(b);
        ex.close();
    }

    static long so(String[] args, String ten, long default) {
        for (String a : args) {
            if (a.startsWith(ten)) {
                return Long.parseLong(a.substring(ten.length()));
            }
        }
        return default;
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
