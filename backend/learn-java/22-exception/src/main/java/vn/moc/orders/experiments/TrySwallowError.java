package vn.moc.orders.experiments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// The second way: catch every Exception and ignore it ("swallowing the error"). The program no longer stops, but...
public class TrySwallowError {

    public static void main(String[] args) throws IOException {
        List<String> line = Files.readAllLines(Path.of("data/morning-shift.txt"));

        System.out.println("Run 1, normal menu: imported " + imported(line, Menu.ofMocShop()) + " orders");
        // A programming error: forgetting to create the menu. Every line throws NullPointerException, and that gets swallowed too.
        System.out.println("Run 2, forgot to create the menu: imported " + imported(line, null) + " orders");
    }

    static int imported(List<String> line, Menu menu) {
        List<Order> order = new ArrayList<>();
        for (String d : line) {
            if (d.isBlank() || d.startsWith("#")) {
                continue;
            }
            try {
                order.add(TryImportWithStream.readDirect(d, menu));
            } catch (Exception e) {
                // skip the bad line
            }
        }
        return order.size();
    }
}
