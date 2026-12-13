package vn.moc.orders.experiments;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import tools.jackson.core.JacksonException;
import vn.moc.orders.OrderStore;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// An error while the file is being written: writing straight to the real file loses the old version; writing to a temp file and renaming does not.
public class TryHalfWrittenFile {

    public static void main(String[] args) throws IOException {
        Menu menu = Menu.ofMocShop();
        OrderStore save = new OrderStore();
        Path file = Path.of("data", "order-book", "half-written.json");

        Order lan = new Order("Lan");
        lan.addItem(menu.pick("tra-dao"), 2);
        Order hung = new Order("Hùng");
        hung.addItem(menu.pick("ca-phe-sua"), 1);
        String json = save.mapper().writeValueAsString(List.of(OrderStore.toJson(lan), OrderStore.toJson(hung)));

        System.out.println("1) Write straight to the real file:");
        save.write(List.of(lan), file);                                  // the correct version from the previous save: 1 order
        System.out.println("  before: " + Files.size(file) + " bytes, read " + save.doc(file).size() + " orders");
        try (BufferedWriter w = Files.newBufferedWriter(file)) {      // opening the file wipes out the old content
            w.write(json, 0, json.length() / 2);
            throw new IllegalStateException("power cut halfway");    // simulated: power cut, disk full...
        } catch (IllegalStateException e) {
            System.out.println("  save failed: " + e.getMessage());
        }
        System.out.println("  after:  " + Files.size(file) + " byte");
        try {
            save.doc(file);
        } catch (JacksonException e) {
            System.out.println("  read back: " + e.getClass().getSimpleName());
        }

        System.out.println("2) Write to a temp file, rename only when done (the way OrderStore.write does it):");
        save.write(List.of(lan), file);
        System.out.println("  before: " + Files.size(file) + " bytes, read " + save.doc(file).size() + " orders");
        Path tmp = Files.createTempFile(file.toAbsolutePath().getParent(), "half-written.json", ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp)) {
            w.write(json, 0, json.length() / 2);
            throw new IllegalStateException("power cut halfway");
        } catch (IllegalStateException e) {
            System.out.println("  save failed: " + e.getMessage() + ", did not reach the rename step");
        } finally {
            Files.deleteIfExists(tmp);
        }
        System.out.println("  after:  " + Files.size(file) + " bytes, read " + save.doc(file).size() + " orders");

        // Rename only when everything is written. ATOMIC_MOVE: the operating system renames in one step, so a reader of the file
        // only sees the old version or the new version, never a half-written one.
        Path tmp2 = Files.createTempFile(file.toAbsolutePath().getParent(), "half-written.json", ".tmp");
        Files.writeString(tmp2, json);
        Files.move(tmp2, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        System.out.println("  saved successfully: " + Files.size(file) + " bytes, read " + save.doc(file).size() + " orders");
    }
}
