package vn.moc.orders.experiments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import vn.moc.orders.OrderStore;
import vn.moc.orders.Order;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;

// An order enters the book at 14:05 Vietnam time (the server runs UTC). Save to JSON, read back, display in the shop's time.
public class TryStorePlacedAt {

    public static void main(String[] args) throws IOException {
        Clock server = Clock.fixed(Instant.parse("2026-12-14T07:05:00Z"), ZoneOffset.UTC);
        DailyOrderBook book = new DailyOrderBook(server);
        Order hung = new Order("Hùng");
        hung.addItem(Menu.ofMocShop().pick("tra-dao"), 2);
        book.receive(hung);

        Path file = Path.of("data", "order-book", "placed-at.json");
        OrderStore save = new OrderStore();
        save.write(List.of(hung), file);
        String json = Files.readString(file);
        System.out.println("in file:      " + json.lines().filter(line -> line.contains("placedAt")).findFirst().orElseThrow().strip());

        Order readBack = save.doc(file).get(0);
        DateTimeFormatter display = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
        System.out.println("read back:            " + readBack.getPlacedAt());
        System.out.println("printed for the shop: " + readBack.getPlacedAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).format(display));
    }
}
