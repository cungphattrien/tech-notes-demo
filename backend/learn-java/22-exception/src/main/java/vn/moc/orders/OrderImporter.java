package vn.moc.orders;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Import orders from the file the cashier counter exports at the end of the shift. One order per line:
//   customer name;item code:quantity,item code:quantity;status
//   Lan;tra-dao:2,banh-mi-que:1;PAID
// Blank lines and lines starting with # are skipped.
public class OrderImporter {

    private final Menu menu;

    public OrderImporter(Menu menu) {
        this.menu = menu;
    }

    // Read the whole file. IOException (missing file, unreadable) is NOT caught here: OrderImporter does not know
    // what to do when the file is missing, so it declares throws and lets the caller (screen, command) decide.
    // try-with-resources: the reader is always closed when leaving the block, even when there is an exception.
    public ImportResult importFile(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {   // reads UTF-8 by default
            return imported(reader);
        }
    }

    public ImportResult imported(BufferedReader reader) throws IOException {
        List<Order> validOrder = new ArrayList<>();
        List<ErrorLine> errorLine = new ArrayList<>();
        String line;
        int lineCount = 0;
        // A while loop instead of a stream: we need the line number, and readLine throws a checked exception (a lambda cannot).
        while ((line = reader.readLine()) != null) {
            lineCount++;
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            try {
                validOrder.add(readLine(line, lineCount));
            } catch (BadOrderLineException e) {
                // Catch EXACTLY the kind we can handle: record the bad line, then read the next one.
                errorLine.add(new ErrorLine(e.getLineCount(), e.getContent(), e.getMessage()));
            }
        }
        return new ImportResult(validOrder, errorLine);
    }

    // Read one line into one Order. Every data error is turned into a BadOrderLineException with the line number.
    public Order readLine(String line, int lineCount) throws BadOrderLineException {
        String[] part = line.split(";", -1);
        if (part.length != 3) {
            throw new BadOrderLineException(lineCount, line, "needs 3 parts separated by ; but has " + part.length);
        }
        try {
            Order order = new Order(part[0]);
            for (String item : part[1].split(",")) {
                String[] codeAndNumber = item.split(":");
                if (codeAndNumber.length != 2) {
                    throw new BadOrderLineException(lineCount, line, "item '" + item + "' must look like code:quantity");
                }
                order.addItem(menu.pick(codeAndNumber[0].strip()), Integer.parseInt(codeAndNumber[1].strip()));
            }
            moveToStatus(order, OrderStatus.valueOf(part[2].strip()));
            return order;
        } catch (IllegalArgumentException e) {
            // NumberFormatException ("hai"), unknown item code, quantity 0, blank name, mistyped status:
            // all of them are IllegalArgumentException (NumberFormatException is its subclass).
            throw new BadOrderLineException(lineCount, line, e.getMessage(), e);
        }
    }

    // A new order is always NEW; it follows the OrderStatus rules to the status written in the file.
    private static void moveToStatus(Order order, OrderStatus target) {
        switch (target) {
            case NEW -> { }
            case PAID -> order.moveTo(OrderStatus.PAID);
            case DONE -> {
                order.moveTo(OrderStatus.PAID);
                order.moveTo(OrderStatus.DONE);
            }
            case CANCELLED -> order.moveTo(OrderStatus.CANCELLED);
        }
    }
}
