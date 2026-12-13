package vn.moc.orders.experiments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// The first approach: read every line, map each line to an Order, collect into a List. Catches no errors.
public class TryImportWithStream {

    public static void main(String[] args) throws IOException {
        Menu menu = Menu.ofMocShop();
        List<String> line = Files.readAllLines(Path.of("data/morning-shift.txt"));

        List<Order> order = line.stream()
                .filter(d -> !d.isBlank() && !d.startsWith("#"))
                .map(d -> readDirect(d, menu))
                .toList();

        System.out.println("Imported " + order.size() + " orders");
    }

    // Read a line directly, trusting that every line is right.
    static Order readDirect(String line, Menu menu) {
        String[] part = line.split(";");
        Order order = new Order(part[0]);
        for (String item : part[1].split(",")) {
            String[] codeAndNumber = item.split(":");
            order.addItem(menu.pick(codeAndNumber[0]), Integer.parseInt(codeAndNumber[1]));
        }
        return order;
    }
}
