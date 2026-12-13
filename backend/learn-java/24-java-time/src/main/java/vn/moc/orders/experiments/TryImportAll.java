package vn.moc.orders.experiments;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import vn.moc.orders.BadOrderLineException;
import vn.moc.orders.ErrorLine;
import vn.moc.orders.ImportResult;
import vn.moc.orders.OrderImporter;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// Import the morning shift order file with OrderImporter: good lines become orders, bad lines become a list of errors with line numbers.
public class TryImportAll {

    public static void main(String[] args) {
        OrderImporter importOrder = new OrderImporter(Menu.ofMocShop());

        try {
            ImportResult res = importOrder.importFile(Path.of("data/morning-shift.txt"));
            System.out.println("Imported " + res.validOrder().size() + " orders:");
            for (Order order : res.validOrder()) {
                System.out.printf("  %-5s %-10s %,d dong%n", order.getCustomerName(), order.getStatus(), order.payable());
            }
            System.out.println(res.errorLine().size() + " error lines:");
            for (ErrorLine error : res.errorLine()) {
                System.out.println("  " + error.reason() + "   <- " + error.content());
            }
        } catch (IOException e) {
            System.out.println("Cannot read the file: " + e);
        }

        // A missing file (the afternoon shift has not exported yet): the specific IOException is NoSuchFileException.
        try {
            importOrder.importFile(Path.of("data/afternoon-shift.txt"));
        } catch (NoSuchFileException e) {
            System.out.println("No file yet: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Cannot read the file: " + e);
        }

        // An exception with a cause: the stack trace has a "Caused by" part that points to the original mistake.
        try {
            importOrder.readLine("Mai;bac-xiu:two;PAID", 4);
        } catch (BadOrderLineException e) {
            e.printStackTrace(System.out);
        }
    }
}
