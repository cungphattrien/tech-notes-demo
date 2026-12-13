package vn.moc.orders.experiments;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Encodings: the word "Hùng" is different bytes depending on the encoding, and reading with the wrong encoding corrupts the data.
public class TryCharsets {

    public static void main(String[] args) throws IOException {
        // 1) A file from an old cash register, written in the windows-1258 encoding instead of UTF-8.
        Charset win1258 = Charset.forName("windows-1258");
        Path oldMachine = Path.of("data", "old-machine.txt");
        Files.writeString(oldMachine, "Hùng;ca-phe-sua:1;DONE\n", win1258);

        System.out.println("bytes of Hùng in UTF-8:        " + hex("Hùng".getBytes(StandardCharsets.UTF_8)));
        System.out.println("bytes of Hùng in windows-1258: " + hex("Hùng".getBytes(win1258)));
        try {
            Files.readString(oldMachine);                                 // UTF-8 by default
        } catch (IOException e) {
            System.out.println("read as UTF-8:          " + e);
        }
        System.out.println("read as windows-1258:   " + Files.readString(oldMachine, win1258).strip());

        // 2) A CSV file saved from Excel as "CSV UTF-8": it has 3 extra BOM bytes (EF BB BF) at the start of the file.
        Path excel = Path.of("data", "from-excel.txt");
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] content = "Lan;tra-dao:2;PAID\n".getBytes(StandardCharsets.UTF_8);
        byte[] all = new byte[bom.length + content.length];
        System.arraycopy(bom, 0, all, 0, bom.length);
        System.arraycopy(content, 0, all, bom.length, content.length);
        Files.write(excel, all);

        List<String> line = Files.readAllLines(excel);
        String name = line.get(0).split(";")[0];
        System.out.println("customer name read:     \"" + name + "\", length " + name.length() + " characters");
        System.out.println("equals \"Lan\"?              " + name.equals("Lan"));
        System.out.println("first character:        U+" + String.format("%04X", (int) name.charAt(0)));
    }

    static String hex(byte[] b) {
        StringBuilder s = new StringBuilder();
        for (byte x : b) {
            s.append(String.format("%02X ", x));
        }
        return s.toString().strip();
    }
}
