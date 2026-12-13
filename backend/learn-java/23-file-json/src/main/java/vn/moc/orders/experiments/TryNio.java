package vn.moc.orders.experiments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.stream.Stream;

// Path and Files: paths, writing to a folder that does not exist yet, creating folders, reading back, counting lines with Files.lines.
public class TryNio {

    public static void main(String[] args) throws IOException {
        Path file = Path.of("data", "order-book", "2026-12-12.txt");
        System.out.println("path:           " + file);
        System.out.println("file name:      " + file.getFileName());
        System.out.println("parent folder:  " + file.getParent());
        System.out.println("absolute has .. " + Path.of("data/order-book/../morning-shift.txt").toAbsolutePath());
        System.out.println("sau normalize:  " + Path.of("data/order-book/../morning-shift.txt").normalize());

        try {
            Files.writeString(file, "Lan;tra-dao:2;PAID\n");
        } catch (NoSuchFileException e) {
            System.out.println("write 1 failed: " + e);
        }

        Files.createDirectories(file.getParent());
        Files.writeString(file, "Lan;tra-dao:2;PAID\nHùng;ca-phe-sua:1;DONE\n");
        System.out.println("write 2:        " + Files.size(file) + " byte");
        System.out.println("read back:      " + Files.readString(file).strip().replace("\n", " | "));

        // Files.lines reads line by line, without loading the whole file into memory. It keeps the file open: you must close it with try-with-resources.
        try (Stream<String> line = Files.lines(file)) {
            System.out.println("line count:     " + line.count());
        }
    }
}
